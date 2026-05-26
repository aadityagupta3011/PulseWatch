package com.pulsewatch.api.dto.ai;

import com.pulsewatch.api.entity.EnvironmentTag;
import com.pulsewatch.api.entity.IncidentSeverity;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AiIncidentAnalysisRequest(
        UUID incidentId,
        UUID monitoredApiId,
        String apiName,
        String endpointUrl,
        EnvironmentTag environment,
        IncidentSeverity currentSeverity,
        String incidentTitle,
        String incidentDescription,
        Instant startedAt,
        List<AiLogSignal> recentLogs) {
}
