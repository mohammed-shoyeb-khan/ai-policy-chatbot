package com.intern.chatbot.prompt;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import com.intern.chatbot.config.AiProperties;
import com.intern.chatbot.llm.LlmClient.Message;
import com.intern.chatbot.rag.VectorStore.ScoredChunk;
import com.intern.chatbot.token.TokenCounter;
import org.springframework.stereotype.Component;

/**
 * Step 7 of RAG: build the final prompt and make sure it fits max-input-tokens.
 *
 * Prompt = [system rules + policy context] + [history] + [question]
 *
 * If it is too big (optimized mode):
 * 1. drop the oldest history messages until rules + question + history fit,
 * 2. then add policy chunks (best score first) only while they still fit.
 */
@Component
public class PromptBuilder {

    public static final String NOT_FOUND = "I could not find that information in the available knowledge base.";

    static final String SYSTEM_RULES = """
            You are a company policy assistant.
            Answer ONLY with facts from the policy context below. Never use outside knowledge or guess.
            For yes/no questions (for example "Can I ...?"), answer yes or no based on the policy and state the actual rule or limit.
            If the context has no information that answers the question, reply exactly: "%s"
            Keep the answer short: 1-3 sentences.""".formatted(NOT_FOUND);

    /** The finished prompt and its token breakdown. */
    public record BuiltPrompt(List<Message> messages,
                              int estimatedInputTokens,
                              int systemTokens,
                              int contextTokens,
                              int historyTokens,
                              int questionTokens,
                              List<ScoredChunk> usedChunks,
                              List<String> sources) {
    }

    private final AiProperties props;
    private final TokenCounter tokens;

    public PromptBuilder(AiProperties props, TokenCounter tokens) {
        this.props = props;
        this.tokens = tokens;
    }

    public BuiltPrompt build(String question, List<ScoredChunk> chunks, List<Message> history) {
        List<Message> keptHistory = new ArrayList<>(history);
        List<ScoredChunk> keptChunks = new ArrayList<>(chunks);

        if (!props.isBaseline()) {
            int max = props.maxInputTokens();
            // Fixed part: rules + question + message overhead.
            int fixed = tokens.count(List.of(Message.system(SYSTEM_RULES + "\n\nPolicy context:\n"),
                    Message.user(question)));

            while (!keptHistory.isEmpty() && fixed + tokens.countMessages(keptHistory) > max) {
                keptHistory.remove(0);
            }
            int room = max - fixed - tokens.countMessages(keptHistory);

            keptChunks = new ArrayList<>();
            int used = 0;
            for (ScoredChunk chunk : chunks) {
                int cost = tokens.count(formatChunk(chunk) + "\n");
                if (used + cost <= room) {
                    keptChunks.add(chunk);
                    used += cost;
                }
            }
        }

        String context = contextBlock(keptChunks);
        List<Message> messages = new ArrayList<>();
        messages.add(Message.system(SYSTEM_RULES + "\n\nPolicy context:\n" + context));
        messages.addAll(keptHistory);
        messages.add(Message.user(question));

        LinkedHashSet<String> sources = new LinkedHashSet<>();
        keptChunks.forEach(c -> sources.add(c.chunk().source()));

        return new BuiltPrompt(
                messages,
                tokens.count(messages),
                tokens.count(SYSTEM_RULES),
                tokens.count(context),
                tokens.countMessages(keptHistory),
                tokens.count(question),
                keptChunks,
                List.copyOf(sources));
    }

    static String contextBlock(List<ScoredChunk> chunks) {
        if (chunks.isEmpty()) {
            return "(no relevant policy text found)";
        }
        StringBuilder sb = new StringBuilder();
        for (ScoredChunk chunk : chunks) {
            sb.append(formatChunk(chunk)).append('\n');
        }
        return sb.toString().trim();
    }

    static String formatChunk(ScoredChunk chunk) {
        return "[" + chunk.chunk().source() + "] " + chunk.chunk().text();
    }
}
