package com.pulsewatch.api.service;

import com.pulsewatch.api.dto.monitoring.ApiStatusResponse;
import com.pulsewatch.api.dto.monitoring.DashboardSummaryResponse;
import com.pulsewatch.api.dto.monitoring.DashboardTrendPoint;
import com.pulsewatch.api.entity.ApiHealthLog;
import com.pulsewatch.api.entity.AvailabilityStatus;
import com.pulsewatch.api.entity.IncidentStatus;
import com.pulsewatch.api.entity.MonitoredApi;
import com.pulsewatch.api.repository.ApiHealthLogRepository;
import com.pulsewatch.api.repository.IncidentRepository;
import com.pulsewatch.api.repository.MonitoredApiRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final MonitoredApiRepository monitoredApiRepository;
    private final IncidentRepository incidentRepository;
    private final ApiHealthLogRepository healthLogRepository;

    @Transactional(readOnly = true)
    @Cacheable("dashboardSummary")
    public DashboardSummaryResponse summary() {
        List<MonitoredApi> allApis = monitoredApiRepository.findAll();
        long totalApis = allApis.size();
        long activeApis = allApis.stream().filter(MonitoredApi::isActive).count();
        long openIncidents = incidentRepository.countByStatus(IncidentStatus.OPEN);

        var logs = healthLogRepository.findByCheckedAtAfter(Instant.now().minus(24, ChronoUnit.HOURS));
        double uptime = logs.isEmpty() ? 100.0 : logs.stream().filter(ApiHealthLog::isHealthy).count() * 100.0 / logs.size();
        double averageLatency = logs.isEmpty() ? 0.0 : logs.stream().mapToLong(ApiHealthLog::getLatencyMs).average().orElse(0.0);
        long failures = logs.stream().filter(log -> !log.isHealthy()).count();
        long downApis = latestStatusCount(allApis, AvailabilityStatus.DOWN) + latestStatusCount(allApis, AvailabilityStatus.TIMEOUT);
        long degradedApis = latestStatusCount(allApis, AvailabilityStatus.DEGRADED);

        return new DashboardSummaryResponse(
                totalApis,
                activeApis,
                openIncidents,
                downApis,
                degradedApis,
                failures,
                uptime,
                averageLatency,
                apiStatuses(allApis),
                latencyTrend());
    }

    private List<ApiStatusResponse> apiStatuses(List<MonitoredApi> apis) {
        Instant since = Instant.now().minus(24, ChronoUnit.HOURS);
        return apis.stream()
                .map(api -> {
                    ApiHealthLog latest = healthLogRepository.findFirstByMonitoredApi_IdOrderByCheckedAtDesc(api.getId())
                            .orElse(null);
                    long checks = healthLogRepository.countChecksSince(api.getId(), since);
                    long healthy = healthLogRepository.countHealthySince(api.getId(), since);
                    long failures = healthLogRepository.countByMonitoredApi_IdAndAvailabilityStatusNotAndCheckedAtAfter(
                            api.getId(), AvailabilityStatus.UP, since);
                    double uptime = checks == 0 ? 100.0 : healthy * 100.0 / checks;
                    return new ApiStatusResponse(
                            api.getId(),
                            api.getName(),
                            api.getUrl(),
                            api.getEnvironment(),
                            latest == null ? AvailabilityStatus.UP : latest.getAvailabilityStatus(),
                            latest == null ? null : latest.getStatusCode(),
                            latest == null ? 0 : latest.getLatencyMs(),
                            uptime,
                            failures,
                            latest == null ? api.getLastCheckedAt() : latest.getCheckedAt());
                })
                .toList();
    }

    private List<DashboardTrendPoint> latencyTrend() {
        Instant now = Instant.now().truncatedTo(ChronoUnit.HOURS);
        List<ApiHealthLog> recentLogs = healthLogRepository.findByCheckedAtAfter(now.minus(6, ChronoUnit.HOURS));
        return java.util.stream.IntStream.rangeClosed(0, 5)
                .mapToObj(offset -> now.minus(5L - offset, ChronoUnit.HOURS))
                .map(hour -> {
                    Instant next = hour.plus(1, ChronoUnit.HOURS);
                    List<ApiHealthLog> bucket = recentLogs.stream()
                            .filter(log -> !log.getCheckedAt().isBefore(hour) && log.getCheckedAt().isBefore(next))
                            .toList();
                    double latency = bucket.stream().mapToLong(ApiHealthLog::getLatencyMs).average().orElse(0.0);
                    long failures = bucket.stream().filter(log -> !log.isHealthy()).count();
                    return new DashboardTrendPoint(hour, latency, failures, bucket.size());
                })
                .toList();
    }

    private long latestStatusCount(List<MonitoredApi> apis, AvailabilityStatus status) {
        return apis.stream()
                .map(api -> healthLogRepository.findFirstByMonitoredApi_IdOrderByCheckedAtDesc(api.getId()).orElse(null))
                .filter(log -> log != null && log.getAvailabilityStatus() == status)
                .count();
    }
}
