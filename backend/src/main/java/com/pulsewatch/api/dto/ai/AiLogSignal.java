package com.pulsewatch.api.dto.ai;

import com.pulsewatch.api.entity.AvailabilityStatus;
import com.pulsewatch.api.entity.FailureType;
import java.time.Instant;

public record AiLogSignal(
        Instant checkedAt,
        Integer statusCode,
        boolean healthy,
        AvailabilityStatus availabilityStatus,
        FailureType failureType,
        boolean timeoutEvent,
        long latencyMs,
        String errorMessage) {
}
