package com.pulsewatch.api.service;

import com.pulsewatch.api.entity.ApiHealthLog;
import com.pulsewatch.api.entity.MonitoredApi;
import com.pulsewatch.api.exception.ResourceNotFoundException;
import com.pulsewatch.api.repository.MonitoredApiRepository;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MonitoringWorkerService {

    private final MonitoredApiRepository monitoredApiRepository;
    private final ApiProbeService apiProbeService;
    private final IncidentService incidentService;
    private final RealtimeEventPublisher realtimeEventPublisher;

    @Transactional
    @CacheEvict(value = {"dashboardSummary", "apiSummaries"}, allEntries = true)
    public void monitor(UUID monitoredApiId) {
        MonitoredApi api = monitoredApiRepository.findById(monitoredApiId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitored API not found"));
        if (!api.isActive()) {
            return;
        }

        ApiHealthLog logEntry = apiProbeService.probe(api);
        api.setLastCheckedAt(logEntry.getCheckedAt() == null ? Instant.now() : logEntry.getCheckedAt());
        incidentService.evaluate(api, logEntry);
        realtimeEventPublisher.publishHealthChange(logEntry);

        log.info("Probe completed: api={}, environment={}, status={}, healthy={}, latencyMs={}",
                api.getName(), api.getEnvironment(), logEntry.getAvailabilityStatus(),
                logEntry.isHealthy(), logEntry.getLatencyMs());
    }
}
