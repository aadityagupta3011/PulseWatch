package com.pulsewatch.api.dto.monitoring;

import com.pulsewatch.api.entity.AvailabilityStatus;
import com.pulsewatch.api.entity.FailureType;
import java.time.Instant;
import java.util.UUID;

public record HealthLogResponse(
        UUID id,
        UUID monitoredApiId,
        Integer statusCode,
        boolean healthy,
        AvailabilityStatus availabilityStatus,
        boolean timeoutEvent,
        FailureType failureType,
        long latencyMs,
        String errorMessage,
        Instant checkedAt) {
}
