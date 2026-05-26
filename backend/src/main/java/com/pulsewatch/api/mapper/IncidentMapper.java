package com.pulsewatch.api.mapper;

import com.pulsewatch.api.dto.monitoring.IncidentResponse;
import com.pulsewatch.api.entity.Incident;
import org.springframework.stereotype.Component;

@Component
public class IncidentMapper {

    public IncidentResponse toResponse(Incident entity) {
        return new IncidentResponse(
                entity.getId(),
                entity.getMonitoredApi().getId(),
                entity.getMonitoredApi().getName(),
                entity.getSeverity(),
                entity.getStatus(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getAiSummary(),
                entity.getStartedAt(),
                entity.getResolvedAt());
    }
}
