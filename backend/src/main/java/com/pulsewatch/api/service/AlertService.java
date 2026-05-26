package com.pulsewatch.api.service;

import com.pulsewatch.api.entity.Alert;
import com.pulsewatch.api.entity.AlertChannel;
import com.pulsewatch.api.entity.Incident;
import com.pulsewatch.api.repository.AlertRepository;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRepository alertRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RealtimeEventPublisher realtimeEventPublisher;

    public void createIncidentAlerts(Incident incident) {
        createAlert(incident, AlertChannel.IN_APP, "pulsewatch://alerts");
        createAlert(incident, AlertChannel.EMAIL, "ops-team@example.com");
        createAlert(incident, AlertChannel.SLACK, "https://hooks.slack.com/services/pulsewatch/example");
        createAlert(incident, AlertChannel.WEBHOOK, "https://alerts.example.com/pulsewatch");
    }

    private Alert createAlert(Incident incident, AlertChannel channel, String destination) {
        Alert alert = new Alert();
        alert.setIncident(incident);
        alert.setChannel(channel);
        alert.setDestination(destination);
        alert.setMessage(incident.getAiSummary());
        Alert saved = alertRepository.save(alert);
        redisTemplate.opsForList().leftPush("alerts:temporary", saved.getId().toString());
        redisTemplate.expire("alerts:temporary", Duration.ofHours(12));
        realtimeEventPublisher.publishAlert(saved);
        log.warn("Incident alert queued: incidentId={}, channel={}, severity={}",
                incident.getId(), channel, incident.getSeverity());
        return saved;
    }
}
