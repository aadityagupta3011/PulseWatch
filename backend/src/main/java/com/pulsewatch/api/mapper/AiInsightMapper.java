package com.pulsewatch.api.mapper;

import com.pulsewatch.api.dto.ai.AiInsightResponse;
import com.pulsewatch.api.entity.AiIncidentInsight;
import com.pulsewatch.api.util.JsonLists;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AiInsightMapper {

    private final JsonLists jsonLists;

    public AiInsightResponse toResponse(AiIncidentInsight insight) {
        return new AiInsightResponse(
                insight.getId(),
                insight.getIncident().getId(),
                insight.getIncident().getTitle(),
                insight.getIncident().getMonitoredApi().getName(),
                insight.getSummary(),
                insight.getProbableRootCause(),
                jsonLists.fromJson(insight.getRecommendationsJson()),
                jsonLists.fromJson(insight.getOptimizationSuggestionsJson()),
                jsonLists.fromJson(insight.getAffectedServicesJson()),
                jsonLists.fromJson(insight.getSuspiciousTrendsJson()),
                insight.getConfidenceScore().doubleValue(),
                insight.getSeverity(),
                insight.getModelProvider(),
                insight.getCreatedAt(),
                insight.getUpdatedAt());
    }
}
