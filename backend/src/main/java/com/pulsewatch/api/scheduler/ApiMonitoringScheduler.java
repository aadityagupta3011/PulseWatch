package com.pulsewatch.api.scheduler;

import com.pulsewatch.api.config.MonitoringProperties;
import com.pulsewatch.api.entity.MonitoredApi;
import com.pulsewatch.api.repository.MonitoredApiRepository;
import com.pulsewatch.api.service.MonitoringWorkerService;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApiMonitoringScheduler {

    private final MonitoringProperties monitoringProperties;
    private final MonitoredApiRepository monitoredApiRepository;
    private final MonitoringWorkerService monitoringWorkerService;
    private final ExecutorService monitoringExecutorService;

    @Scheduled(fixedDelayString = "${pulsewatch.monitoring.interval-ms}")
    public void runHealthChecks() {
        if (!monitoringProperties.schedulerEnabled()) {
            return;
        }

        Instant now = Instant.now();
        monitoredApiRepository.findByActiveTrue().stream()
                .filter(api -> isDue(api, now))
                .forEach(api -> monitoringExecutorService.submit(() -> monitorSafely(api)));
    }

    private boolean isDue(MonitoredApi api, Instant now) {
        return api.getLastCheckedAt() == null
                || Duration.between(api.getLastCheckedAt(), now).getSeconds() >= api.getCheckIntervalSeconds();
    }

    private void monitorSafely(MonitoredApi api) {
        try {
            monitoringWorkerService.monitor(api.getId());
        } catch (Exception ex) {
            log.error("Monitoring worker failed for apiId={}", api.getId(), ex);
        }
    }
}
