package com.pulsewatch.api.service;

import com.pulsewatch.api.dto.realtime.AlertEvent;
import com.pulsewatch.api.dto.realtime.AiInsightEvent;
import com.pulsewatch.api.dto.realtime.HealthChangeEvent;
import com.pulsewatch.api.dto.realtime.IncidentEvent;
import com.pulsewatch.api.entity.Alert;
import com.pulsewatch.api.entity.AiIncidentInsight;
import com.pulsewatch.api.entity.ApiHealthLog;
import com.pulsewatch.api.entity.Incident;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RealtimeEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public void publishHealthChange(ApiHealthLog log) {
        messagingTemplate.convertAndSend("/topic/health", new HealthChangeEvent(
                log.getMonitoredApi().getId(),
                log.getMonitoredApi().getName(),
                log.getAvailabilityStatus(),
                log.getStatusCode(),
                log.getLatencyMs(),
                log.isHealthy(),
                log.getCheckedAt()));
        if (log.getFailureType() != null) {
            messagingTemplate.convertAndSend("/topic/latency-spikes", new HealthChangeEvent(
                    log.getMonitoredApi().getId(),
                    log.getMonitoredApi().getName(),
                    log.getAvailabilityStatus(),
                    log.getStatusCode(),
                    log.getLatencyMs(),
                    log.isHealthy(),
                    log.getCheckedAt()));
        }
    }

    public void publishIncident(Incident incident) {
        messagingTemplate.convertAndSend("/topic/incidents", new IncidentEvent(
                incident.getId(),
                incident.getMonitoredApi().getId(),
                incident.getTitle(),
                incident.getSeverity(),
                incident.getStatus(),
                incident.getStartedAt()));
    }

    public void publishAlert(Alert alert) {
        messagingTemplate.convertAndSend("/topic/alerts", new AlertEvent(
                alert.getId(),
                alert.getIncident().getId(),
                alert.getChannel(),
                alert.getMessage(),
                alert.getCreatedAt()));
    }

    public void publishAiInsight(AiIncidentInsight insight) {
        messagingTemplate.convertAndSend("/topic/ai-insights", new AiInsightEvent(
                insight.getId(),
                insight.getIncident().getId(),
                insight.getSummary(),
                insight.getSeverity(),
                insight.getConfidenceScore().doubleValue(),
                insight.getCreatedAt()));
    }
}
