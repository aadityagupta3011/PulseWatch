package com.pulsewatch.api.repository;

import com.pulsewatch.api.entity.Incident;
import com.pulsewatch.api.entity.IncidentStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident, UUID> {
    List<Incident> findTop25ByOrderByStartedAtDesc();
    Page<Incident> findAllByOrderByStartedAtDesc(Pageable pageable);
    Optional<Incident> findFirstByMonitoredApi_IdAndStatusOrderByStartedAtDesc(UUID monitoredApiId, IncidentStatus status);
    long countByStatus(IncidentStatus status);
}
