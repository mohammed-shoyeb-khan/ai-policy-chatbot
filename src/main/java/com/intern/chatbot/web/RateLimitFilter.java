package com.intern.chatbot.web;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import com.intern.chatbot.config.RateLimitProperties;
import com.intern.chatbot.usage.UsageTracker;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Rate limiting with Bucket4j ("token bucket"):
 * every user/IP gets a bucket with N tokens per minute (rate-limit.requests-per-minute).
 * Each POST /api/chat takes one token. Empty bucket -> HTTP 429 Too Many Requests.
 *
 * This is separate from the daily cost budget (BudgetService).
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final RateLimitProperties props;
    private final UsageTracker usage;

    public RateLimitFilter(RateLimitProperties props, UsageTracker usage) {
        this.props = props;
        this.usage = usage;
    }

    /** Only the chat endpoint is limited (it is the one that costs money). */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("POST".equalsIgnoreCase(request.getMethod()) && "/api/chat".equals(request.getRequestURI()));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String userId = UserIdResolver.resolve(request);
        Bucket bucket = buckets.computeIfAbsent(userId, id -> newBucket());
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        if (probe.isConsumed()) {
            response.setHeader("X-RateLimit-Remaining", String.valueOf(probe.getRemainingTokens()));
            chain.doFilter(request, response);
            return;
        }

        usage.recordRateLimited();
        long waitSeconds = Math.max(1, TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()));
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader("Retry-After", String.valueOf(waitSeconds));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("""
                {"error":"RATE_LIMIT_EXCEEDED","message":"Too many requests. The limit is %d per minute. \
                Please wait %d seconds and try again."}"""
                .formatted(props.requestsPerMinute(), waitSeconds));
    }

    private Bucket newBucket() {
        int perMinute = props.requestsPerMinute();
        return Bucket.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(perMinute)
                        .refillGreedy(perMinute, Duration.ofMinutes(1))
                        .build())
                .build();
    }
}
