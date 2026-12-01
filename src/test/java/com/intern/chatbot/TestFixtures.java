package com.intern.chatbot;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import com.intern.chatbot.chat.ChatService;
import com.intern.chatbot.config.AiProperties;
import com.intern.chatbot.memory.ConversationMemory;
import com.intern.chatbot.memory.ConversationStore;
import com.intern.chatbot.prompt.PromptBuilder;
import com.intern.chatbot.rag.DocumentLoader;
import com.intern.chatbot.rag.RetrievalService;
import com.intern.chatbot.rag.VectorStore;
import com.intern.chatbot.token.TokenCounter;
import com.intern.chatbot.usage.BudgetService;
import com.intern.chatbot.usage.CostCalculator;
import com.intern.chatbot.usage.UsageTracker;

/** Builds the app's objects by hand for fast unit tests (no Spring, no internet). */
public final class TestFixtures {

    private TestFixtures() {
    }

    /** Same limits as application.yml (min-similarity tuned for the fake embeddings). */
    public static AiProperties props(String mode, int maxInputTokens, int maxHistoryTokens,
                                     long dailyTokens, double dailyCost) {
        return props(mode, maxInputTokens, maxHistoryTokens, dailyTokens, dailyCost, 0);
    }

    public static AiProperties props(String mode, int maxInputTokens, int maxHistoryTokens,
                                     long dailyTokens, double dailyCost, double dailyCostTotal) {
        return new AiProperties(mode, 5, 0.35, maxInputTokens, 500, 5, maxHistoryTokens, 5,
                new AiProperties.Baseline(15, 1000),
                new AiProperties.Pricing(0.00015, 0.0006, 0.00002),
                new AiProperties.Budget(dailyTokens, dailyCost, dailyCostTotal));
    }

    public static AiProperties props() {
        return props("optimized", 4000, 1200, 10_000, 0.10);
    }

    /** A clock we can move forward in tests (for "new day" checks). */
    public static class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-12-01T10:00:00Z");

        public void plusDays(long days) {
            now = now.plusSeconds(days * 86_400);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    /** All the pieces of the chat pipeline, wired together. */
    public static final class App {
        public final FakeLlmClient llm = new FakeLlmClient();
        public final MutableClock clock = new MutableClock();
        public final AiProperties props;
        public final TokenCounter tokens = new TokenCounter();
        public final CostCalculator costs;
        public final UsageTracker usage;
        public final BudgetService budget;
        public final ConversationStore conversations = new ConversationStore();
        public final RetrievalService retrieval;
        public final ChatService chat;

        public App(AiProperties props) {
            this.props = props;
            this.costs = new CostCalculator(props);
            this.usage = new UsageTracker(clock, props, costs);
            this.budget = new BudgetService(usage, props);
            VectorStore store = new VectorStore(new DocumentLoader(), llm, usage);
            this.retrieval = new RetrievalService(store, llm, props);
            this.chat = new ChatService(conversations, new ConversationMemory(props, tokens), retrieval,
                    new PromptBuilder(props, tokens), llm, costs, usage, budget, props);
        }
    }
}
