package com.pulsewatch.api.dto.ai;

public record AiPromptTemplateResponse(
        String systemPrompt,
        String incidentAnalysisPrompt) {
}
