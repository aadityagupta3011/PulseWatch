package com.pulsewatch.api.service;

import com.pulsewatch.api.dto.monitoring.HealthLogResponse;
import com.pulsewatch.api.dto.monitoring.IncidentResponse;
import com.pulsewatch.api.entity.ApiHealthLog;
import com.pulsewatch.api.entity.FailureType;
import com.pulsewatch.api.entity.Incident;
import com.pulsewatch.api.entity.IncidentSeverity;
import com.pulsewatch.api.entity.IncidentStatus;
import com.pulsewatch.api.entity.MonitoredApi;
import com.pulsewatch.api.mapper.HealthLogMapper;
import com.pulsewatch.api.mapper.IncidentMapper;
import com.pulsewatch.api.repository.ApiHealthLogRepository;
import com.pulsewatch.api.repository.IncidentRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final ApiHealthLogRepository healthLogRepository;
    private final IncidentMapper incidentMapper;
    private final HealthLogMapper healthLogMapper;
    private final AiIncidentSummaryService aiIncidentSummaryService;
    private final AlertService alertService;
    private final RealtimeEventPublisher realtimeEventPublisher;
    private final AiAnalysisQueueService aiAnalysisQueueService;

    @Transactional
    public void evaluate(MonitoredApi api, ApiHealthLog log) {
        if (!log.isHealthy() && shouldOpenIncident(api, log)) {
            incidentRepository.findFirstByMonitoredApi_IdAndStatusOrderByStartedAtDesc(api.getId(), IncidentStatus.OPEN)
                    .orElseGet(() -> openIncident(api, log));
            return;
        }

        incidentRepository.findFirstByMonitoredApi_IdAndStatusOrderByStartedAtDesc(api.getId(), IncidentStatus.OPEN)
                .ifPresent(this::resolveIncident);
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> recentIncidents() {
        return incidentRepository.findTop25ByOrderByStartedAtDesc().stream()
                .map(incidentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<IncidentResponse> incidents(Pageable pageable) {
        return incidentRepository.findAllByOrderByStartedAtDesc(pageable)
                .map(incidentMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<HealthLogResponse> recentHealthLogs(UUID monitoredApiId) {
        return healthLogRepository.findTop50ByMonitoredApi_IdOrderByCheckedAtDesc(monitoredApiId).stream()
                .map(healthLogMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<HealthLogResponse> healthLogs(UUID monitoredApiId, Pageable pageable) {
        return healthLogRepository.findByMonitoredApi_IdOrderByCheckedAtDesc(monitoredApiId, pageable)
                .map(healthLogMapper::toResponse);
    }

    private Incident openIncident(MonitoredApi api, ApiHealthLog log) {
        Incident incident = new Incident();
        incident.setMonitoredApi(api);
        incident.setSeverity(classify(log));
        incident.setTitle(buildTitle(api, log));
        incident.setDescription(buildDescription(log));
        incident.setAiSummary(aiIncidentSummaryService.summarize(api, log));
        Incident saved = incidentRepository.save(incident);
        realtimeEventPublisher.publishIncident(saved);
        alertService.createIncidentAlerts(saved);
        aiAnalysisQueueService.enqueueIncident(saved);
        return saved;
    }

    private void resolveIncident(Incident incident) {
        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setResolvedAt(Instant.now());
        realtimeEventPublisher.publishIncident(incident);
    }

    private IncidentSeverity classify(ApiHealthLog log) {
        if (log.getFailureType() == FailureType.UNREACHABLE || log.getFailureType() == FailureType.TIMEOUT) {
            return IncidentSeverity.CRITICAL;
        }
        if (log.getStatusCode() == null || log.getStatusCode() >= 500) {
            return IncidentSeverity.HIGH;
        }
        if (log.getLatencyMs() > 5000) {
            return IncidentSeverity.HIGH;
        }
        return IncidentSeverity.MEDIUM;
    }

    private boolean shouldOpenIncident(MonitoredApi api, ApiHealthLog currentLog) {
        if (currentLog.getFailureType() == FailureType.UNREACHABLE) {
            return true;
        }

        List<ApiHealthLog> recent = healthLogRepository.findTop10ByMonitoredApi_IdOrderByCheckedAtDesc(api.getId());
        long repeated5xx = recent.stream()
                .filter(log -> log.getStatusCode() != null && log.getStatusCode() >= 500)
                .count();
        long latencyBreaches = recent.stream()
                .filter(log -> log.getFailureType() == FailureType.LATENCY_THRESHOLD)
                .count();
        long timeouts = recent.stream()
                .filter(ApiHealthLog::isTimeoutEvent)
                .count();

        return repeated5xx >= 3
                || latencyBreaches >= 3
                || timeouts >= 3
                || currentLog.getFailureType() == FailureType.UNEXPECTED_STATUS
                || currentLog.getFailureType() == FailureType.CLIENT_ERROR;
    }

    private String buildTitle(MonitoredApi api, ApiHealthLog log) {
        if (log.getFailureType() == null) {
            return "Health check failed for " + api.getName();
        }
        return switch (log.getFailureType()) {
            case HTTP_5XX -> "Repeated server errors for " + api.getName();
            case LATENCY_THRESHOLD -> "Latency threshold breached for " + api.getName();
            case TIMEOUT -> "Timeout spike detected for " + api.getName();
            case UNREACHABLE -> "API unreachable: " + api.getName();
            case CLIENT_ERROR, UNEXPECTED_STATUS -> "Unexpected response from " + api.getName();
        };
    }

    private String buildDescription(ApiHealthLog log) {
        if (log.getErrorMessage() != null && !log.getErrorMessage().isBlank()) {
            return log.getErrorMessage();
        }
        return "Latest status=%s, availability=%s, latencyMs=%s, failureType=%s"
                .formatted(log.getStatusCode(), log.getAvailabilityStatus(), log.getLatencyMs(), log.getFailureType());
    }
}
