package com.pulsewatch.api.dto.ai;

import com.pulsewatch.api.entity.IncidentSeverity;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AiInsightResponse(
        UUID id,
        UUID incidentId,
        String incidentTitle,
        String apiName,
        String summary,
        String probableRootCause,
        List<String> recommendations,
        List<String> optimizationSuggestions,
        List<String> affectedServices,
        List<String> suspiciousTrends,
        double confidenceScore,
        IncidentSeverity severity,
        String modelProvider,
        Instant createdAt,
        Instant updatedAt) {
}
