package com.pulsewatch.api.service;

import com.pulsewatch.api.dto.ai.AiPromptTemplateResponse;
import org.springframework.stereotype.Service;

@Service
public class AiPromptTemplateService {

    public AiPromptTemplateResponse templates() {
        return new AiPromptTemplateResponse(systemPrompt(), incidentAnalysisPrompt());
    }

    public String systemPrompt() {
        return """
                You are PulseWatch Incident Intelligence. Analyze API health logs like an SRE.
                Be specific, cite the dominant signal, avoid speculation beyond the evidence, and return concise actionable output.
                Classify severity using LOW, MEDIUM, HIGH, or CRITICAL.
                Confidence must reflect signal strength and log volume.
                """.trim();
    }

    public String incidentAnalysisPrompt() {
        return """
                Given an incident, endpoint metadata, and recent health logs:
                1. Identify recurring failures, timeout patterns, abnormal latency spikes, and suspicious error trends.
                2. Produce one executive summary sentence.
                3. Suggest probable root cause, affected services, debugging steps, and optimization actions.
                4. Return structured JSON matching the PulseWatch AI response schema.
                """.trim();
    }
}
