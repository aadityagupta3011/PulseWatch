package com.pulsewatch.api.mapper;

import com.pulsewatch.api.dto.monitoring.MonitoredApiRequest;
import com.pulsewatch.api.dto.monitoring.MonitoredApiResponse;
import com.pulsewatch.api.entity.MonitoredApi;
import com.pulsewatch.api.util.JsonMaps;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MonitoredApiMapper {

    private final JsonMaps jsonMaps;

    public MonitoredApi toEntity(MonitoredApiRequest request) {
        MonitoredApi entity = new MonitoredApi();
        updateEntity(entity, request);
        return entity;
    }

    public void updateEntity(MonitoredApi entity, MonitoredApiRequest request) {
        entity.setName(request.name());
        entity.setUrl(request.url());
        entity.setHttpMethod(request.httpMethod());
        entity.setHeadersJson(jsonMaps.toJson(request.headers()));
        entity.setTimeoutMs(request.timeoutMs());
        entity.setExpectedStatus(request.expectedStatus());
        entity.setCheckIntervalSeconds(request.checkIntervalSeconds());
        entity.setEnvironment(request.environment());
        entity.setLatencyThresholdMs(request.latencyThresholdMs());
        entity.setActive(request.active());
    }

    public MonitoredApiResponse toResponse(MonitoredApi entity) {
        return new MonitoredApiResponse(
                entity.getId(),
                entity.getName(),
                entity.getUrl(),
                entity.getHttpMethod(),
                jsonMaps.fromJson(entity.getHeadersJson()),
                entity.getTimeoutMs(),
                entity.getExpectedStatus(),
                entity.isActive(),
                entity.getCheckIntervalSeconds(),
                entity.getEnvironment(),
                entity.getLatencyThresholdMs(),
                entity.getLastCheckedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
