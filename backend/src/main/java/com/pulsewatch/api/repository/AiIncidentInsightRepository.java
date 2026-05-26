package com.pulsewatch.api.repository;

import com.pulsewatch.api.entity.AiIncidentInsight;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiIncidentInsightRepository extends JpaRepository<AiIncidentInsight, UUID> {
    Optional<AiIncidentInsight> findByIncident_Id(UUID incidentId);
    List<AiIncidentInsight> findTop12ByOrderByCreatedAtDesc();
}
