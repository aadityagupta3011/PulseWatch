package com.pulsewatch.api.dto.monitoring;

import com.pulsewatch.api.entity.EnvironmentTag;
import com.pulsewatch.api.entity.HttpMethodType;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record MonitoredApiResponse(
        UUID id,
        String name,
        String url,
        HttpMethodType httpMethod,
        Map<String, String> headers,
        int timeoutMs,
        int expectedStatus,
        boolean active,
        int checkIntervalSeconds,
        EnvironmentTag environment,
        long latencyThresholdMs,
        Instant lastCheckedAt,
        Instant createdAt,
        Instant updatedAt) {
}
