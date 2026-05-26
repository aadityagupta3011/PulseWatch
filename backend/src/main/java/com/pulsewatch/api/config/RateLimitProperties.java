package com.pulsewatch.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pulsewatch.rate-limit")
public record RateLimitProperties(
        boolean enabled,
        long ipCapacity,
        long ipRefillPerMinute,
        long userCapacity,
        long userRefillPerMinute) {
}
