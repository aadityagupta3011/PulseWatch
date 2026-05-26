package com.pulsewatch.api.dto.ai;

import com.pulsewatch.api.entity.IncidentSeverity;
import java.util.List;

public record AiIncidentAnalysisResponse(
        String summary,
        String probableRootCause,
        List<String> debuggingRecommendations,
        List<String> optimizationSuggestions,
        List<String> affectedServices,
        List<String> suspiciousTrends,
        double confidenceScore,
        IncidentSeverity severity,
        String modelProvider) {
}
