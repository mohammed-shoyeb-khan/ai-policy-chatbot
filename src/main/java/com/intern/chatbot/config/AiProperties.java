package com.intern.chatbot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * All settings under "ai:" in application.yml.
 * Changing a number in application.yml changes the behaviour - no Java change needed.
 */
@ConfigurationProperties(prefix = "ai")
public record AiProperties(
        String mode,               // "optimized" or "baseline"
        int topK,                  // how many chunks to search for
        double minSimilarity,      // chunks with a lower score are dropped
        int maxInputTokens,        // hard limit for the whole prompt
        int maxOutputTokens,       // hard limit for the answer
        int maxContextChunks,      // most policy chunks sent to the AI
        int maxHistoryTokens,      // most history tokens sent to the AI
        int recentExchanges,       // last N question+answer pairs kept word for word
        Baseline baseline,
        Pricing pricing,
        Budget budget) {

    /** Settings used only in baseline mode (for the experiment). */
    public record Baseline(int topK, int maxOutputTokens) {
    }

    /** Prices are configured, never hard-coded. */
    public record Pricing(double inputCostPer1kTokens,
                          double outputCostPer1kTokens,
                          double embeddingCostPer1kTokens) {
    }

    /**
     * Daily limits per user, plus one limit for the whole service (all users together).
     * maxDailyCostTotal = 0 means "no service-wide limit".
     */
    public record Budget(long maxDailyTokensPerUser, double maxDailyCostPerUser, double maxDailyCostTotal) {
    }

    public boolean isBaseline() {
        return "baseline".equalsIgnoreCase(mode);
    }

    public String modeName() {
        return isBaseline() ? "baseline" : "optimized";
    }
}
