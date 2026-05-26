package com.pulsewatch.api.controller;

import com.pulsewatch.api.dto.ai.AiInsightResponse;
import com.pulsewatch.api.dto.ai.AiPromptTemplateResponse;
import com.pulsewatch.api.dto.common.ApiResponse;
import com.pulsewatch.api.service.AiInsightService;
import com.pulsewatch.api.service.AiPromptTemplateService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ai")
public class AiIntelligenceController {

    private final AiInsightService insightService;
    private final AiPromptTemplateService promptTemplateService;

    @GetMapping("/insights")
    public ApiResponse<List<AiInsightResponse>> recentInsights() {
        return ApiResponse.success("AI insights retrieved", insightService.recentInsights());
    }

    @GetMapping("/incidents/{incidentId}/insight")
    public ApiResponse<AiInsightResponse> incidentInsight(@PathVariable UUID incidentId) {
        return ApiResponse.success("AI incident insight retrieved", insightService.insightForIncident(incidentId));
    }

    @GetMapping("/prompt-templates")
    public ApiResponse<AiPromptTemplateResponse> promptTemplates() {
        return ApiResponse.success("AI prompt templates retrieved", promptTemplateService.templates());
    }
}
