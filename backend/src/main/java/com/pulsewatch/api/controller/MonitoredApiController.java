package com.pulsewatch.api.controller;

import com.pulsewatch.api.dto.common.ApiResponse;
import com.pulsewatch.api.dto.monitoring.HealthLogResponse;
import com.pulsewatch.api.dto.monitoring.MonitoredApiRequest;
import com.pulsewatch.api.dto.monitoring.MonitoredApiResponse;
import com.pulsewatch.api.security.Permission;
import com.pulsewatch.api.service.IncidentService;
import com.pulsewatch.api.service.MonitoredApiService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/monitored-apis")
public class MonitoredApiController {

    private final MonitoredApiService monitoredApiService;
    private final IncidentService incidentService;

    @GetMapping
    public ApiResponse<List<MonitoredApiResponse>> list() {
        return ApiResponse.success("Monitored APIs retrieved", monitoredApiService.findAll());
    }

    @PostMapping
    @PreAuthorize(Permission.MANAGE_APIS)
    public ResponseEntity<ApiResponse<MonitoredApiResponse>> create(@Valid @RequestBody MonitoredApiRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Monitored API created", monitoredApiService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize(Permission.MANAGE_APIS)
    public ApiResponse<MonitoredApiResponse> update(@PathVariable UUID id, @Valid @RequestBody MonitoredApiRequest request) {
        return ApiResponse.success("Monitored API updated", monitoredApiService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(Permission.ADMIN_ONLY)
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        monitoredApiService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/health-logs")
    public ApiResponse<List<HealthLogResponse>> healthLogs(@PathVariable UUID id) {
        return ApiResponse.success("Health logs retrieved", incidentService.recentHealthLogs(id));
    }

    @GetMapping("/{id}/health-logs/page")
    public ApiResponse<Page<HealthLogResponse>> healthLogsPage(@PathVariable UUID id, Pageable pageable) {
        return ApiResponse.success("Health logs retrieved", incidentService.healthLogs(id, pageable));
    }
}
