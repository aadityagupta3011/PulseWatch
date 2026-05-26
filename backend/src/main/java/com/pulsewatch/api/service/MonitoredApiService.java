package com.pulsewatch.api.service;

import com.pulsewatch.api.dto.monitoring.MonitoredApiRequest;
import com.pulsewatch.api.dto.monitoring.MonitoredApiResponse;
import com.pulsewatch.api.entity.MonitoredApi;
import com.pulsewatch.api.exception.ResourceNotFoundException;
import com.pulsewatch.api.mapper.MonitoredApiMapper;
import com.pulsewatch.api.repository.MonitoredApiRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MonitoredApiService {

    private final MonitoredApiRepository monitoredApiRepository;
    private final MonitoredApiMapper monitoredApiMapper;

    @Transactional(readOnly = true)
    @Cacheable("monitoredApis")
    public List<MonitoredApiResponse> findAll() {
        return monitoredApiRepository.findAll().stream()
                .map(monitoredApiMapper::toResponse)
                .toList();
    }

    @Transactional
    @CacheEvict(value = {"monitoredApis", "dashboardSummary", "apiSummaries"}, allEntries = true)
    public MonitoredApiResponse create(MonitoredApiRequest request) {
        MonitoredApi api = monitoredApiMapper.toEntity(request);
        return monitoredApiMapper.toResponse(monitoredApiRepository.save(api));
    }

    @Transactional
    @CacheEvict(value = {"monitoredApis", "dashboardSummary", "apiSummaries"}, allEntries = true)
    public MonitoredApiResponse update(UUID id, MonitoredApiRequest request) {
        MonitoredApi api = getEntity(id);
        monitoredApiMapper.updateEntity(api, request);
        return monitoredApiMapper.toResponse(api);
    }

    @Transactional
    @CacheEvict(value = {"monitoredApis", "dashboardSummary", "apiSummaries"}, allEntries = true)
    public void delete(UUID id) {
        MonitoredApi api = getEntity(id);
        monitoredApiRepository.delete(api);
    }

    public MonitoredApi getEntity(UUID id) {
        return monitoredApiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Monitored API not found"));
    }
}
