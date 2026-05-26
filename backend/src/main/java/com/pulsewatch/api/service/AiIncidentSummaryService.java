package com.pulsewatch.api.service;

import com.pulsewatch.api.entity.ApiHealthLog;
import com.pulsewatch.api.entity.MonitoredApi;
import org.springframework.stereotype.Service;

@Service
public class AiIncidentSummaryService {

    public String summarize(MonitoredApi api, ApiHealthLog log) {
        String reason = log.getErrorMessage() == null ? "unexpected response status" : log.getErrorMessage();
        return """
                PulseWatch detected a probable service incident for %s.
                Endpoint: %s %s.
                Latest signal: status=%s, latency=%sms, reason=%s.
                Recommended triage: validate upstream availability, inspect recent deployments, compare error-rate and latency dashboards, then verify dependency health.
                """.formatted(
                api.getName(),
                api.getHttpMethod(),
                api.getUrl(),
                log.getStatusCode(),
                log.getLatencyMs(),
                reason).trim();
    }
}
