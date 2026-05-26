package com.pulsewatch.api.dto.realtime;

import com.pulsewatch.api.entity.IncidentSeverity;
import java.time.Instant;
import java.util.UUID;

public record AiInsightEvent(
        UUID insightId,
        UUID incidentId,
        String summary,
        IncidentSeverity severity,
        double confidenceScore,
        Instant createdAt) {
}
