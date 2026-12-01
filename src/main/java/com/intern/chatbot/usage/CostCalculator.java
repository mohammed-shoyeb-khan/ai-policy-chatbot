package com.intern.chatbot.usage;

import com.intern.chatbot.config.AiProperties;
import com.intern.chatbot.config.AiProperties.Pricing;
import org.springframework.stereotype.Component;

/**
 * Turns tokens into money using the prices from application.yml.
 * No provider price is written in the code.
 */
@Component
public class CostCalculator {

    private final AiProperties props;

    public CostCalculator(AiProperties props) {
        this.props = props;
    }

    /** Cost of one chat call: input tokens + output tokens. */
    public double chatCost(int inputTokens, int outputTokens) {
        Pricing p = props.pricing();
        return inputTokens / 1000.0 * p.inputCostPer1kTokens()
                + outputTokens / 1000.0 * p.outputCostPer1kTokens();
    }

    /** Cost of turning text into vectors (embeddings). */
    public double embeddingCost(int tokens) {
        return tokens / 1000.0 * props.pricing().embeddingCostPer1kTokens();
    }

    /** Round to 6 decimal places so the numbers are easy to read. */
    public static double round(double value) {
        return Math.round(value * 1_000_000d) / 1_000_000d;
    }
}
