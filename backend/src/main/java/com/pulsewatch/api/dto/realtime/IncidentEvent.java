package com.pulsewatch.api.dto.realtime;

import com.pulsewatch.api.entity.IncidentSeverity;
import com.pulsewatch.api.entity.IncidentStatus;
import java.time.Instant;
import java.util.UUID;

public record IncidentEvent(
        UUID incidentId,
        UUID monitoredApiId,
        String title,
        IncidentSeverity severity,
        IncidentStatus status,
        Instant occurredAt) {
}
