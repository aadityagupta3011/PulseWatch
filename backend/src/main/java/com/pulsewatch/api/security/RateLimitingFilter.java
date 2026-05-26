package com.pulsewatch.api.security;

import com.pulsewatch.api.config.RateLimitProperties;
import com.pulsewatch.api.dto.common.ApiResponse;
import com.pulsewatch.api.dto.common.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class RateLimitingFilter extends OncePerRequestFilter {

    private final RateLimitProperties properties;
    private final RedisTokenBucketRateLimiter rateLimiter;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!properties.enabled() || isExempt(request)) {
            chain.doFilter(request, response);
            return;
        }

        RateLimitDecision ipDecision = rateLimiter.consume(
                "ip:" + clientIp(request),
                properties.ipCapacity(),
                properties.ipRefillPerMinute());
        if (!ipDecision.allowed()) {
            reject(response, ipDecision, "IP rate limit exceeded");
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getName())) {
            RateLimitDecision userDecision = rateLimiter.consume(
                    "user:" + authentication.getName(),
                    properties.userCapacity(),
                    properties.userRefillPerMinute());
            if (!userDecision.allowed()) {
                reject(response, userDecision, "User rate limit exceeded");
                return;
            }
            response.setHeader("X-RateLimit-User-Remaining", String.valueOf(userDecision.remainingTokens()));
        }

        response.setHeader("X-RateLimit-IP-Remaining", String.valueOf(ipDecision.remainingTokens()));
        chain.doFilter(request, response);
    }

    private boolean isExempt(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.contains("/actuator/health")
                || path.contains("/swagger-ui")
                || path.contains("/v3/api-docs")
                || path.contains("/ws");
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void reject(HttpServletResponse response, RateLimitDecision decision, String message) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("Retry-After", String.valueOf(decision.retryAfterSeconds()));
        objectMapper.writeValue(response.getOutputStream(),
                ApiResponse.failure(message, ErrorResponse.of("RATE_LIMITED", message, Map.of())));
    }
}
