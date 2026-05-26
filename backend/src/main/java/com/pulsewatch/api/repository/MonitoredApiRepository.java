package com.pulsewatch.api.repository;

import com.pulsewatch.api.entity.MonitoredApi;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonitoredApiRepository extends JpaRepository<MonitoredApi, UUID> {
    List<MonitoredApi> findByActiveTrue();
}
