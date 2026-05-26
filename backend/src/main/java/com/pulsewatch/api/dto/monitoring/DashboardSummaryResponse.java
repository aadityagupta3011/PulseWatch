package com.pulsewatch.api.dto.monitoring;

import java.util.List;

public record DashboardSummaryResponse(
        long monitoredApis,
        long activeApis,
        long openIncidents,
        long downApis,
        long degradedApis,
        long totalFailures,
        double uptimePercentage,
        double averageLatencyMs,
        List<ApiStatusResponse> apiStatuses,
        List<DashboardTrendPoint> latencyTrend) {
}
