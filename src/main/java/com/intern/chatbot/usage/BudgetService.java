package com.intern.chatbot.usage;

import java.util.Optional;

import com.intern.chatbot.config.AiProperties;
import com.intern.chatbot.usage.UsageTracker.DailyUsage;
import org.springframework.stereotype.Service;

/**
 * The daily token/cost budget. This is a separate control from the rate limit:
 * - rate limit = how OFTEN a user may ask (per minute)
 * - budget     = how MUCH a user may spend (per day)
 */
@Service
public class BudgetService {

    private final UsageTracker usage;
    private final AiProperties props;

    public BudgetService(UsageTracker usage, AiProperties props) {
        this.usage = usage;
        this.props = props;
    }

    /**
     * Returns a message if the user has reached the budget (and records the blocked request),
     * or empty if the user may continue.
     */
    public Optional<String> checkBudget(String userId) {
        DailyUsage today = usage.today(userId);
        long maxTokens = props.budget().maxDailyTokensPerUser();
        double maxCost = props.budget().maxDailyCostPerUser();
        double maxServiceCost = props.budget().maxDailyCostTotal();

        String reason = null;
        if (maxServiceCost > 0 && usage.serviceToday().cost() >= maxServiceCost) {
            // Safety net for a public deployment: all users together cannot spend more than this per day.
            reason = "total daily cost budget of $" + maxServiceCost + " for all users";
        } else if (today.tokens() >= maxTokens) {
            reason = "daily token budget of " + maxTokens + " tokens";
        } else if (today.cost() >= maxCost) {
            reason = "daily cost budget of $" + maxCost;
        }
        if (reason == null) {
            return Optional.empty();
        }
        usage.recordBlocked(userId, "Reached " + reason);
        return Optional.of("The configured daily AI budget has been reached (" + reason
                + "). The question was not sent to the AI. Please try again tomorrow.");
    }
}
