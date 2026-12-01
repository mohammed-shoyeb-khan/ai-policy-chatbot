package com.intern.chatbot;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.intern.chatbot.config.AiProperties;
import com.intern.chatbot.llm.LlmClient.Message;
import com.intern.chatbot.memory.Conversation.ChatMessage;
import com.intern.chatbot.memory.ConversationMemory;
import com.intern.chatbot.memory.ConversationMemory.History;
import com.intern.chatbot.prompt.PromptBuilder;
import com.intern.chatbot.prompt.PromptBuilder.BuiltPrompt;
import com.intern.chatbot.rag.DocumentChunk;
import com.intern.chatbot.rag.VectorStore.ScoredChunk;
import com.intern.chatbot.token.TokenCounter;
import com.intern.chatbot.usage.CostCalculator;
import org.junit.jupiter.api.Test;

/** Token-limit, conversation-memory and cost tests. */
class TokenAndMemoryTest {

    private final TokenCounter tokens = new TokenCounter();

    // ---------- Token limits ----------

    @Test
    void promptNeverExceedsMaxInputTokens() {
        AiProperties props = TestFixtures.props("optimized", 300, 1200, 10_000, 0.10);
        List<ScoredChunk> bigChunks = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            bigChunks.add(chunk("Policy line number " + i + " " + "with many extra words ".repeat(10)));
        }

        BuiltPrompt prompt = new PromptBuilder(props, tokens).build("How many leave days?", bigChunks, List.of());

        assertThat(prompt.estimatedInputTokens()).isLessThanOrEqualTo(300);
        assertThat(prompt.usedChunks().size()).isGreaterThan(0).isLessThan(20);
    }

    @Test
    void historyIsDroppedBeforeTheLimitIsBroken() {
        AiProperties props = TestFixtures.props("optimized", 250, 1200, 10_000, 0.10);
        List<Message> longHistory = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            longHistory.add(Message.user("Old question " + i + " " + "padding ".repeat(20)));
        }

        BuiltPrompt prompt = new PromptBuilder(props, tokens)
                .build("How many leave days?", List.of(chunk("Annual Leave: 24 days.")), longHistory);

        assertThat(prompt.estimatedInputTokens()).isLessThanOrEqualTo(250);
        assertThat(prompt.usedChunks()).hasSize(1);
    }

    @Test
    void baselineModeDoesNotTrim() {
        AiProperties props = TestFixtures.props("baseline", 300, 1200, 10_000, 0.10);
        List<ScoredChunk> bigChunks = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            bigChunks.add(chunk("Policy line " + i + " " + "with many extra words ".repeat(10)));
        }

        BuiltPrompt prompt = new PromptBuilder(props, tokens).build("Question?", bigChunks, List.of());

        assertThat(prompt.usedChunks()).hasSize(20);
        assertThat(prompt.estimatedInputTokens()).isGreaterThan(300);
    }

    @Test
    void trimsTextToATokenCount() {
        String text = "word ".repeat(500);
        assertThat(tokens.count(tokens.trimToTokens(text, 50))).isLessThanOrEqualTo(50);
    }

    // ---------- Conversation memory ----------

    @Test
    void keepsRecentWindowAndSummarizesOlderMessages() {
        ConversationMemory memory = new ConversationMemory(TestFixtures.props(), tokens);

        History history = memory.buildHistory(exchanges(12));

        assertThat(history.summarized()).isTrue();
        assertThat(history.messages()).hasSize(1 + 10); // summary + last 5 exchanges
        assertThat(history.messages().get(0).content()).contains("Question 0").doesNotContain("Question 7");
        assertThat(history.messages().get(1).content()).contains("Question 7");
        assertThat(history.tokens()).isLessThanOrEqualTo(1200);
    }

    @Test
    void historyRespectsMaxHistoryTokens() {
        ConversationMemory memory = new ConversationMemory(
                TestFixtures.props("optimized", 4000, 80, 10_000, 0.10), tokens);

        History history = memory.buildHistory(exchanges(12));

        assertThat(history.tokens()).isLessThanOrEqualTo(80);
        assertThat(history.droppedMessages()).isPositive();
    }

    @Test
    void baselineSendsTheWholeConversation() {
        ConversationMemory memory = new ConversationMemory(
                TestFixtures.props("baseline", 4000, 1200, 10_000, 0.10), tokens);

        assertThat(memory.buildHistory(exchanges(12)).messages()).hasSize(24);
    }

    // ---------- Cost ----------

    @Test
    void costUsesConfiguredPrices() {
        CostCalculator costs = new CostCalculator(TestFixtures.props());
        // 1000 input * 0.00015 + 1000 output * 0.0006
        assertThat(costs.chatCost(1000, 1000)).isEqualTo(0.00075, org.assertj.core.data.Offset.offset(1e-9));
        assertThat(costs.embeddingCost(1000)).isEqualTo(0.00002, org.assertj.core.data.Offset.offset(1e-9));
    }

    private static List<ChatMessage> exchanges(int count) {
        List<ChatMessage> messages = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            messages.add(new ChatMessage("user", "Question " + i + " about the leave policy?", Instant.now()));
            messages.add(new ChatMessage("assistant", "Answer " + i + " with some policy details.", Instant.now()));
        }
        return messages;
    }

    private static ScoredChunk chunk(String text) {
        return new ScoredChunk(new DocumentChunk(text.substring(0, 10), "Test.txt", text), 0.9);
    }
}
