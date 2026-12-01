package com.intern.chatbot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Settings under "rate-limit:" in application.yml. */
@ConfigurationProperties(prefix = "rate-limit")
public record RateLimitProperties(int requestsPerMinute) {
}
