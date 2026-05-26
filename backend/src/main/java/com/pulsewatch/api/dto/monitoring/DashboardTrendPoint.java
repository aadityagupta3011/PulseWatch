package com.pulsewatch.api.dto.monitoring;

import java.time.Instant;

public record DashboardTrendPoint(
        Instant timestamp,
        double averageLatencyMs,
        long failures,
        long checks) {
}
