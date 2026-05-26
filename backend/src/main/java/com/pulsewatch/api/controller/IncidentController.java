package com.pulsewatch.api.controller;

import com.pulsewatch.api.dto.common.ApiResponse;
import com.pulsewatch.api.dto.monitoring.IncidentResponse;
import com.pulsewatch.api.service.IncidentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    @GetMapping
    public ApiResponse<List<IncidentResponse>> recent() {
        return ApiResponse.success("Incidents retrieved", incidentService.recentIncidents());
    }

    @GetMapping("/page")
    public ApiResponse<Page<IncidentResponse>> page(Pageable pageable) {
        return ApiResponse.success("Incidents retrieved", incidentService.incidents(pageable));
    }
}
