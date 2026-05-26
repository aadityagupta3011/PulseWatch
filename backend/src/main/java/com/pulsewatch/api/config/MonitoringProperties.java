package com.pulsewatch.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pulsewatch.monitoring")
public record MonitoringProperties(
        boolean schedulerEnabled,
        long intervalMs,
        long timeoutMs,
        long slowThresholdMs) {
}
