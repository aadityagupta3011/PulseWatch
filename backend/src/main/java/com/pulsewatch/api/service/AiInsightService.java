package com.pulsewatch.api.service;

import com.pulsewatch.api.dto.ai.AiIncidentAnalysisResponse;
import com.pulsewatch.api.dto.ai.AiInsightResponse;
import com.pulsewatch.api.entity.AiIncidentInsight;
import com.pulsewatch.api.entity.Incident;
import com.pulsewatch.api.mapper.AiInsightMapper;
import com.pulsewatch.api.repository.AiIncidentInsightRepository;
import com.pulsewatch.api.util.JsonLists;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AiInsightService {

    private final AiIncidentInsightRepository insightRepository;
    private final AiInsightMapper insightMapper;
    private final JsonLists jsonLists;

    @Transactional
    public AiIncidentInsight upsertInsight(Incident incident, AiIncidentAnalysisResponse response) {
        AiIncidentInsight insight = insightRepository.findByIncident_Id(incident.getId())
                .orElseGet(AiIncidentInsight::new);
        insight.setIncident(incident);
        insight.setSummary(response.summary());
        insight.setProbableRootCause(response.probableRootCause());
        insight.setRecommendationsJson(jsonLists.toJson(response.debuggingRecommendations()));
        insight.setOptimizationSuggestionsJson(jsonLists.toJson(response.optimizationSuggestions()));
        insight.setAffectedServicesJson(jsonLists.toJson(response.affectedServices()));
        insight.setSuspiciousTrendsJson(jsonLists.toJson(response.suspiciousTrends()));
        insight.setConfidenceScore(BigDecimal.valueOf(Math.max(0.0, Math.min(1.0, response.confidenceScore()))));
        insight.setSeverity(response.severity());
        insight.setModelProvider(response.modelProvider() == null ? "python-anomaly-service" : response.modelProvider());
        insight.setUpdatedAt(Instant.now());
        return insightRepository.save(insight);
    }

    @Transactional(readOnly = true)
    public List<AiInsightResponse> recentInsights() {
        return insightRepository.findTop12ByOrderByCreatedAtDesc().stream()
                .map(insightMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AiInsightResponse insightForIncident(UUID incidentId) {
        return insightRepository.findByIncident_Id(incidentId)
                .map(insightMapper::toResponse)
                .orElse(null);
    }
}
