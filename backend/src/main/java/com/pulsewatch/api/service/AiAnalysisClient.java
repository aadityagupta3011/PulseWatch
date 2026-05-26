package com.pulsewatch.api.service;

import com.pulsewatch.api.dto.ai.AiIncidentAnalysisRequest;
import com.pulsewatch.api.dto.ai.AiIncidentAnalysisResponse;

public interface AiAnalysisClient {
    AiIncidentAnalysisResponse analyzeIncident(AiIncidentAnalysisRequest request);
}
