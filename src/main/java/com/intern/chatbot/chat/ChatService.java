package com.intern.chatbot.chat;

import java.util.List;
import java.util.Optional;

import com.intern.chatbot.chat.ChatDtos.ChatRequest;
import com.intern.chatbot.chat.ChatDtos.ChatResponse;
import com.intern.chatbot.chat.ChatDtos.Usage;
import com.intern.chatbot.config.AiProperties;
import com.intern.chatbot.llm.LlmClient;
import com.intern.chatbot.llm.LlmClient.ChatResult;
import com.intern.chatbot.memory.Conversation;
import com.intern.chatbot.memory.Conversation.ChatMessage;
import com.intern.chatbot.memory.ConversationMemory;
import com.intern.chatbot.memory.ConversationMemory.History;
import com.intern.chatbot.memory.ConversationStore;
import com.intern.chatbot.prompt.PromptBuilder;
import com.intern.chatbot.prompt.PromptBuilder.BuiltPrompt;
import com.intern.chatbot.rag.RetrievalService;
import com.intern.chatbot.rag.RetrievalService.RetrievalResult;
import com.intern.chatbot.usage.BudgetService;
import com.intern.chatbot.usage.CostCalculator;
import com.intern.chatbot.usage.UsageTracker;
import com.intern.chatbot.usage.UsageTracker.RequestUsage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * The full pipeline for one question:
 *
 * budget check -> retrieval (RAG) -> history (memory) -> prompt + token limits
 *   -> AI call -> cost -> save conversation -> record usage
 */
@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    /** Follow-up questions shorter than this get the previous question added for search. */
    private static final int SHORT_FOLLOW_UP_WORDS = 6;

    private final ConversationStore conversations;
    private final ConversationMemory memory;
    private final RetrievalService retrieval;
    private final PromptBuilder prompts;
    private final LlmClient llm;
    private final CostCalculator costs;
    private final UsageTracker usage;
    private final BudgetService budget;
    private final AiProperties props;

    public ChatService(ConversationStore conversations, ConversationMemory memory, RetrievalService retrieval,
                       PromptBuilder prompts, LlmClient llm, CostCalculator costs, UsageTracker usage,
                       BudgetService budget, AiProperties props) {
        this.conversations = conversations;
        this.memory = memory;
        this.retrieval = retrieval;
        this.prompts = prompts;
        this.llm = llm;
        this.costs = costs;
        this.usage = usage;
        this.budget = budget;
        this.props = props;
    }

    public ChatResponse chat(String userId, ChatRequest request) {
        Conversation conversation = conversations.getOrCreate(request.conversationId(), userId);
        String question = request.message().trim();

        // 1. Daily budget: stop BEFORE spending anything.
        Optional<String> blocked = budget.checkBudget(userId);
        if (blocked.isPresent()) {
            log.info("Blocked by budget: user={} conversation={}", userId, conversation.getId());
            Usage none = new Usage(0, 0, 0, 0, 0, 0, 0, 0, props.modeName());
            return new ChatResponse(conversation.getId(), blocked.get(), List.of(), none, true);
        }

        // 2. Retrieval (RAG).
        List<ChatMessage> previous = conversation.getMessages();
        RetrievalResult found = retrieval.retrieve(searchText(question, previous));
        double embeddingCost = costs.embeddingCost(found.embeddingTokens());

        // 3. Nothing relevant found: answer "not found" WITHOUT calling the AI (saves tokens).
        if (found.chunks().isEmpty()) {
            return notFound(userId, conversation, question, found.embeddingTokens(), embeddingCost);
        }

        // 4. Controlled history + prompt that respects max-input-tokens.
        History history = memory.buildHistory(previous);
        BuiltPrompt prompt = prompts.build(question, found.chunks(), history.messages());
        if (prompt.usedChunks().isEmpty()) {
            return notFound(userId, conversation, question, found.embeddingTokens(), embeddingCost);
        }

        // 5. Call the AI with an output limit.
        int maxOutput = props.isBaseline() ? props.baseline().maxOutputTokens() : props.maxOutputTokens();
        ChatResult result = llm.chat(prompt.messages(), maxOutput);

        String answer = result.text().isBlank() ? PromptBuilder.NOT_FOUND : result.text();
        // Hide sources only when the WHOLE answer is "not found" (a mixed answer still used the policy).
        boolean answerFound = !answer.trim().equalsIgnoreCase(PromptBuilder.NOT_FOUND);
        List<String> sources = answerFound ? prompt.sources() : List.of();

        // 6. Real token numbers from OpenAI (fall back to our own count if missing).
        int inputTokens = result.inputTokens() > 0 ? result.inputTokens() : prompt.estimatedInputTokens();
        int outputTokens = result.outputTokens();
        double cost = costs.chatCost(inputTokens, outputTokens) + embeddingCost;

        conversation.addExchange(question, answer);
        usage.recordRequest(userId, new RequestUsage(inputTokens, outputTokens, prompt.systemTokens(),
                prompt.contextTokens(), prompt.historyTokens(), prompt.questionTokens(),
                found.embeddingTokens(), cost, true));

        // Log numbers only - never the question, the answer or the key.
        log.info("Chat user={} conversation={} mode={} chunks={}/{} in={} out={} ctx={} hist={} cost={}",
                userId, conversation.getId(), props.modeName(), prompt.usedChunks().size(),
                found.retrievedCount(), inputTokens, outputTokens, prompt.contextTokens(),
                prompt.historyTokens(), CostCalculator.round(cost));

        Usage usageInfo = new Usage(inputTokens, outputTokens, inputTokens + outputTokens,
                CostCalculator.round(cost), prompt.contextTokens(), prompt.historyTokens(),
                found.embeddingTokens(), prompt.usedChunks().size(), props.modeName());
        return new ChatResponse(conversation.getId(), answer, sources, usageInfo, false);
    }

    /**
     * Short follow-ups like "And sick leave?" do not say what they are about,
     * so the previous question is added to the SEARCH text (not to the prompt).
     */
    static String searchText(String question, List<ChatMessage> previous) {
        int words = question.split("\\s+").length;
        if (words >= SHORT_FOLLOW_UP_WORDS) {
            return question;
        }
        for (int i = previous.size() - 1; i >= 0; i--) {
            if ("user".equals(previous.get(i).role())) {
                return previous.get(i).content() + " " + question;
            }
        }
        return question;
    }

    private ChatResponse notFound(String userId, Conversation conversation, String question,
                                  int embeddingTokens, double embeddingCost) {
        conversation.addExchange(question, PromptBuilder.NOT_FOUND);
        usage.recordRequest(userId, new RequestUsage(0, 0, 0, 0, 0, 0, embeddingTokens, embeddingCost, false));
        log.info("No relevant context: user={} conversation={} (AI not called)", userId, conversation.getId());
        Usage usageInfo = new Usage(0, 0, 0, CostCalculator.round(embeddingCost), 0, 0, embeddingTokens, 0,
                props.modeName());
        return new ChatResponse(conversation.getId(), PromptBuilder.NOT_FOUND, List.of(), usageInfo, false);
    }
}
