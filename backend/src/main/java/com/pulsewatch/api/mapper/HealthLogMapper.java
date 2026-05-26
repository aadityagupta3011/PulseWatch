package com.pulsewatch.api.mapper;

import com.pulsewatch.api.dto.monitoring.HealthLogResponse;
import com.pulsewatch.api.entity.ApiHealthLog;
import org.springframework.stereotype.Component;

@Component
public class HealthLogMapper {

    public HealthLogResponse toResponse(ApiHealthLog entity) {
        return new HealthLogResponse(
                entity.getId(),
                entity.getMonitoredApi().getId(),
                entity.getStatusCode(),
                entity.isHealthy(),
                entity.getAvailabilityStatus(),
                entity.isTimeoutEvent(),
                entity.getFailureType(),
                entity.getLatencyMs(),
                entity.getErrorMessage(),
                entity.getCheckedAt());
    }
}
