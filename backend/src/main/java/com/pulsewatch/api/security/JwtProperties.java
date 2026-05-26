package com.pulsewatch.api.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pulsewatch.security")
public record JwtProperties(
        String jwtSecret,
        long accessTokenExpirationMinutes,
        long refreshTokenExpirationDays,
        boolean refreshCookieSecure) {
}
