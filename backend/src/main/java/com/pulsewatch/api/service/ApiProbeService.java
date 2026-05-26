package com.pulsewatch.api.service;

import com.pulsewatch.api.config.MonitoringProperties;
import com.pulsewatch.api.entity.AvailabilityStatus;
import com.pulsewatch.api.entity.ApiHealthLog;
import com.pulsewatch.api.entity.FailureType;
import com.pulsewatch.api.entity.MonitoredApi;
import com.pulsewatch.api.repository.ApiHealthLogRepository;
import com.pulsewatch.api.util.JsonMaps;
import com.pulsewatch.api.util.LatencyTimer;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import java.time.Duration;
import java.util.Map;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApiProbeService {

    private final ApiHealthLogRepository healthLogRepository;
    private final MonitoringProperties monitoringProperties;
    private final WebClient.Builder webClientBuilder;
    private final JsonMaps jsonMaps;
    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final RetryRegistry retryRegistry;

    public ApiHealthLog probe(MonitoredApi api) {
        LatencyTimer timer = LatencyTimer.start();
        ApiHealthLog logEntry = new ApiHealthLog();
        logEntry.setMonitoredApi(api);

        try {
            Integer status = executeWithResilience(api);

            long latency = timer.elapsedMillis();
            logEntry.setStatusCode(status);
            logEntry.setLatencyMs(latency);
            classifyHttpResult(api, logEntry, status, latency);
        } catch (Exception ex) {
            applyProbeFallback(api, logEntry, ex, timer.elapsedMillis());
        }

        return healthLogRepository.save(logEntry);
    }

    private void applyProbeFallback(MonitoredApi api, ApiHealthLog logEntry, Exception ex, long latencyMs) {
        logEntry.setLatencyMs(latencyMs);
        logEntry.setHealthy(false);
        logEntry.setAvailabilityStatus(isTimeout(ex) ? AvailabilityStatus.TIMEOUT : AvailabilityStatus.DOWN);
        logEntry.setTimeoutEvent(isTimeout(ex));
        logEntry.setFailureType(isTimeout(ex) ? FailureType.TIMEOUT : FailureType.UNREACHABLE);
        logEntry.setErrorMessage(ex.getMessage());
        log.debug("API probe fallback applied for {}: {}", api.getName(), ex.getMessage());
    }

    private Integer executeWithResilience(MonitoredApi api) {
        Supplier<Integer> supplier = () -> executeRequest(api);
        var circuitBreaker = circuitBreakerRegistry.circuitBreaker("api-probe-" + api.getId());
        var retry = retryRegistry.retry("api-probe-" + api.getId());
        Supplier<Integer> decorated = io.github.resilience4j.retry.Retry
                .decorateSupplier(retry, io.github.resilience4j.circuitbreaker.CircuitBreaker
                        .decorateSupplier(circuitBreaker, supplier));
        return decorated.get();
    }

    private Integer executeRequest(MonitoredApi api) {
        Map<String, String> headers = jsonMaps.fromJson(api.getHeadersJson());
        return webClientBuilder.build()
                .method(HttpMethod.valueOf(api.getHttpMethod().name()))
                .uri(api.getUrl())
                .headers(httpHeaders -> headers.forEach(httpHeaders::set))
                .exchangeToMono(response -> response.releaseBody()
                        .thenReturn(response.statusCode()))
                .map(HttpStatusCode::value)
                .timeout(Duration.ofMillis(resolveTimeout(api)))
                .block();
    }

    private void classifyHttpResult(MonitoredApi api, ApiHealthLog logEntry, Integer status, long latency) {
        if (status == null) {
            logEntry.setHealthy(false);
            logEntry.setAvailabilityStatus(AvailabilityStatus.DOWN);
            logEntry.setFailureType(FailureType.UNREACHABLE);
            return;
        }
        if (status >= 500) {
            logEntry.setHealthy(false);
            logEntry.setAvailabilityStatus(AvailabilityStatus.DOWN);
            logEntry.setFailureType(FailureType.HTTP_5XX);
            return;
        }
        if (status != api.getExpectedStatus()) {
            logEntry.setHealthy(false);
            logEntry.setAvailabilityStatus(status >= 400 ? AvailabilityStatus.DOWN : AvailabilityStatus.DEGRADED);
            logEntry.setFailureType(status >= 400 ? FailureType.CLIENT_ERROR : FailureType.UNEXPECTED_STATUS);
            return;
        }
        if (latency > resolveLatencyThreshold(api)) {
            logEntry.setHealthy(false);
            logEntry.setAvailabilityStatus(AvailabilityStatus.DEGRADED);
            logEntry.setFailureType(FailureType.LATENCY_THRESHOLD);
            return;
        }
        logEntry.setHealthy(true);
        logEntry.setAvailabilityStatus(AvailabilityStatus.UP);
    }

    private boolean isTimeout(Throwable throwable) {
        String message = throwable.getMessage();
        return message != null && message.toLowerCase().contains("timeout");
    }

    private long resolveTimeout(MonitoredApi api) {
        return api.getTimeoutMs() > 0 ? api.getTimeoutMs() : monitoringProperties.timeoutMs();
    }

    private long resolveLatencyThreshold(MonitoredApi api) {
        return api.getLatencyThresholdMs() > 0 ? api.getLatencyThresholdMs() : monitoringProperties.slowThresholdMs();
    }
}
