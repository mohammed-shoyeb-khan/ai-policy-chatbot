package com.intern.chatbot.usage;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.intern.chatbot.config.AiProperties;
import org.springframework.stereotype.Component;

/**
 * Remembers where every token and every cent went.
 * Data is kept in memory (it resets when the app restarts).
 */
@Component
public class UsageTracker {

    /** The token numbers for one chat request. */
    public record RequestUsage(
            int inputTokens,        // everything sent to the AI (real number from OpenAI)
            int outputTokens,       // the answer
            int systemTokens,       // the fixed instructions
            int contextTokens,      // policy text found by retrieval
            int historyTokens,      // earlier conversation
            int questionTokens,     // the user's question
            int embeddingTokens,    // turning the question into a vector
            double cost,
            boolean llmCalled) {

        public int totalTokens() {
            return inputTokens + outputTokens;
        }
    }

    /** One blocked request, so we can show why it was blocked. */
    public record BlockedRequest(Instant time, String userId, String reason) {
    }

    /** What one user has used today. */
    public record DailyUsage(LocalDate date, long tokens, double cost) {
    }

    /** The JSON returned by GET /api/usage. */
    public record UsageReport(
            String mode,
            long requests,
            long llmCalls,
            long answeredWithoutLlm,
            long blockedByBudget,
            long rateLimited,
            long inputTokens,
            long outputTokens,
            long totalTokens,
            double estimatedCost,
            Breakdown breakdown,
            Averages averages,
            Today today,
            ServiceToday serviceToday,
            List<BlockedRequest> recentBlockedRequests) {
    }

    /** What the whole service (all users together) has spent today. */
    public record ServiceToday(double costUsed, double costLimit) {
    }

    /** Where the input tokens went. */
    public record Breakdown(long systemPromptTokens, long contextTokens, long historyTokens,
                            long questionTokens, long queryEmbeddingTokens, long indexingEmbeddingTokens) {
    }

    /** Average per answered request (used for the baseline vs optimized experiment). */
    public record Averages(double inputTokensPerRequest, double outputTokensPerRequest,
                           double totalTokensPerRequest, double costPerRequest) {
    }

    /** The calling user's daily budget status. */
    public record Today(String userId, long tokensUsed, long tokenLimit, double costUsed, double costLimit) {
    }

    private static final int MAX_BLOCKED_KEPT = 50;

    private final Clock clock;
    private final AiProperties props;
    private final CostCalculator costs;

    private long requests;
    private long llmCalls;
    private long blockedByBudget;
    private long rateLimited;
    private long inputTokens;
    private long outputTokens;
    private long systemTokens;
    private long contextTokens;
    private long historyTokens;
    private long questionTokens;
    private long queryEmbeddingTokens;
    private long indexingTokens;
    private double cost;
    private final Deque<BlockedRequest> blocked = new ArrayDeque<>();
    private final Map<String, DailyUsage> daily = new HashMap<>();
    private DailyUsage service;   // all users together, today

    public UsageTracker(Clock clock, AiProperties props, CostCalculator costs) {
        this.clock = clock;
        this.props = props;
        this.costs = costs;
    }

    public synchronized void recordRequest(String userId, RequestUsage u) {
        requests++;
        if (u.llmCalled()) {
            llmCalls++;
        }
        inputTokens += u.inputTokens();
        outputTokens += u.outputTokens();
        systemTokens += u.systemTokens();
        contextTokens += u.contextTokens();
        historyTokens += u.historyTokens();
        questionTokens += u.questionTokens();
        queryEmbeddingTokens += u.embeddingTokens();
        cost += u.cost();

        DailyUsage today = today(userId);
        daily.put(userId, new DailyUsage(today.date(), today.tokens() + u.totalTokens(), today.cost() + u.cost()));
        addToService(u.totalTokens(), u.cost());
    }

    private void addToService(long tokens, double addedCost) {
        DailyUsage s = serviceToday();
        service = new DailyUsage(s.date(), s.tokens() + tokens, s.cost() + addedCost);
    }

    /** Today's usage of the whole service (starts again at zero every new day). */
    public synchronized DailyUsage serviceToday() {
        LocalDate date = LocalDate.now(clock);
        if (service == null || !service.date().equals(date)) {
            service = new DailyUsage(date, 0, 0);
        }
        return service;
    }

    public synchronized void recordBlocked(String userId, String reason) {
        blockedByBudget++;
        blocked.addFirst(new BlockedRequest(Instant.now(clock), userId, reason));
        while (blocked.size() > MAX_BLOCKED_KEPT) {
            blocked.removeLast();
        }
    }

    public synchronized void recordRateLimited() {
        rateLimited++;
    }

    /** Embedding the knowledge base once at start-up. */
    public synchronized void recordIndexing(int tokens) {
        indexingTokens += tokens;
        cost += costs.embeddingCost(tokens);
        addToService(0, costs.embeddingCost(tokens));
    }

    /** Today's usage for one user (starts again at zero every new day). */
    public synchronized DailyUsage today(String userId) {
        LocalDate date = LocalDate.now(clock);
        DailyUsage usage = daily.get(userId);
        if (usage == null || !usage.date().equals(date)) {
            usage = new DailyUsage(date, 0, 0);
            daily.put(userId, usage);
        }
        return usage;
    }

    public synchronized UsageReport report(String userId) {
        long total = inputTokens + outputTokens;
        double n = Math.max(1, requests);
        DailyUsage mine = today(userId);
        return new UsageReport(
                props.modeName(),
                requests,
                llmCalls,
                requests - llmCalls,
                blockedByBudget,
                rateLimited,
                inputTokens,
                outputTokens,
                total,
                CostCalculator.round(cost),
                new Breakdown(systemTokens, contextTokens, historyTokens, questionTokens,
                        queryEmbeddingTokens, indexingTokens),
                new Averages(round1(inputTokens / n), round1(outputTokens / n), round1(total / n),
                        CostCalculator.round(cost / n)),
                new Today(userId, mine.tokens(), props.budget().maxDailyTokensPerUser(),
                        CostCalculator.round(mine.cost()), props.budget().maxDailyCostPerUser()),
                new ServiceToday(CostCalculator.round(serviceToday().cost()), props.budget().maxDailyCostTotal()),
                new ArrayList<>(blocked));
    }

    /**
     * Start the statistics from zero (handy between the two experiment runs).
     * The daily budgets are NOT reset, so nobody can use this to get around them.
     */
    public synchronized void reset() {
        requests = llmCalls = blockedByBudget = rateLimited = 0;
        inputTokens = outputTokens = systemTokens = contextTokens = historyTokens = 0;
        questionTokens = queryEmbeddingTokens = indexingTokens = 0;
        cost = 0;
        blocked.clear();
    }

    private static double round1(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
