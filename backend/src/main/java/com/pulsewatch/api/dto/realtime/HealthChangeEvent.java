package com.pulsewatch.api.dto.realtime;

import com.pulsewatch.api.entity.AvailabilityStatus;
import java.time.Instant;
import java.util.UUID;

public record HealthChangeEvent(
        UUID monitoredApiId,
        String apiName,
        AvailabilityStatus availabilityStatus,
        Integer statusCode,
        long latencyMs,
        boolean healthy,
        Instant checkedAt) {
}
