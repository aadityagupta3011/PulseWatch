package com.pulsewatch.api.service;

import com.pulsewatch.api.config.AiProperties;
import com.pulsewatch.api.dto.ai.AiIncidentAnalysisRequest;
import com.pulsewatch.api.dto.ai.AiIncidentAnalysisResponse;
import io.github.resilience4j.retry.RetryRegistry;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class PythonAiAnalysisClient implements AiAnalysisClient {

    private final AiProperties aiProperties;
    private final WebClient.Builder webClientBuilder;
    private final RetryRegistry retryRegistry;

    @Override
    public AiIncidentAnalysisResponse analyzeIncident(AiIncidentAnalysisRequest request) {
        Supplier<AiIncidentAnalysisResponse> supplier = () -> webClientBuilder.build()
                .post()
                .uri(aiProperties.serviceUrl() + "/analyze/incident")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AiIncidentAnalysisResponse.class)
                .block();

        return io.github.resilience4j.retry.Retry
                .decorateSupplier(retryRegistry.retry("ai-analysis"), supplier)
                .get();
    }
}
