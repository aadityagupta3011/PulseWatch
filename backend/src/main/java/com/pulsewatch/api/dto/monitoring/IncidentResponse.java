package com.pulsewatch.api.dto.monitoring;

import com.pulsewatch.api.entity.IncidentSeverity;
import com.pulsewatch.api.entity.IncidentStatus;
import java.time.Instant;
import java.util.UUID;

public record IncidentResponse(
        UUID id,
        UUID monitoredApiId,
        String apiName,
        IncidentSeverity severity,
        IncidentStatus status,
        String title,
        String description,
        String aiSummary,
        Instant startedAt,
        Instant resolvedAt) {
}
