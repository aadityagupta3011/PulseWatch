package com.pulsewatch.api.security;

public record RateLimitDecision(boolean allowed, long remainingTokens, long retryAfterSeconds) {
}
