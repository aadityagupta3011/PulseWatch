package com.pulsewatch.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pulsewatch.ai")
public record AiProperties(
        String provider,
        String serviceUrl,
        int jobBatchSize,
        long jobIntervalMs,
        String apiKey) {
}
