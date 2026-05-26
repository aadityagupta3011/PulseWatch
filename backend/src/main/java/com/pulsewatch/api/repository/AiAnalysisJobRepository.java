package com.pulsewatch.api.repository;

import com.pulsewatch.api.entity.AiAnalysisJob;
import com.pulsewatch.api.entity.AiJobStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiAnalysisJobRepository extends JpaRepository<AiAnalysisJob, UUID> {
    List<AiAnalysisJob> findByStatusOrderByCreatedAtAsc(AiJobStatus status, Pageable pageable);
    boolean existsByIncident_IdAndStatusIn(UUID incidentId, List<AiJobStatus> statuses);
}
