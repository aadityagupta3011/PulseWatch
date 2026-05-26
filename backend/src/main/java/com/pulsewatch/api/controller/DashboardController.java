package com.pulsewatch.api.controller;

import com.pulsewatch.api.dto.common.ApiResponse;
import com.pulsewatch.api.dto.monitoring.DashboardSummaryResponse;
import com.pulsewatch.api.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/monitoring")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    public ApiResponse<DashboardSummaryResponse> summary() {
        return ApiResponse.success("Dashboard summary retrieved", dashboardService.summary());
    }
}
