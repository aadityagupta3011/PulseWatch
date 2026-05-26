package com.pulsewatch.api.dto.monitoring;

import com.pulsewatch.api.entity.EnvironmentTag;
import com.pulsewatch.api.entity.HttpMethodType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.hibernate.validator.constraints.URL;

public record MonitoredApiRequest(
        @NotBlank @Size(max = 160) String name,
        @URL @NotBlank String url,
        @NotNull HttpMethodType httpMethod,
        Map<@Size(max = 120) String, @Size(max = 500) String> headers,
        @Min(500) @Max(60000) int timeoutMs,
        @Min(100) @Max(599) int expectedStatus,
        @Min(15) @Max(86400) int checkIntervalSeconds,
        @NotNull EnvironmentTag environment,
        @Min(50) @Max(120000) long latencyThresholdMs,
        boolean active) {
}
