package com.pulsewatch.api.dto.monitoring;

import com.pulsewatch.api.entity.AvailabilityStatus;
import com.pulsewatch.api.entity.EnvironmentTag;
import java.time.Instant;
import java.util.UUID;

public record ApiStatusResponse(
        UUID id,
        String name,
        String url,
        EnvironmentTag environment,
        AvailabilityStatus availabilityStatus,
        Integer lastStatusCode,
        long lastLatencyMs,
        double uptimePercentage,
        long failures,
        Instant lastCheckedAt) {
}
