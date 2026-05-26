package com.pulsewatch.api.repository;

import com.pulsewatch.api.entity.ApiHealthLog;
import com.pulsewatch.api.entity.AvailabilityStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApiHealthLogRepository extends JpaRepository<ApiHealthLog, UUID> {
    List<ApiHealthLog> findTop50ByMonitoredApi_IdOrderByCheckedAtDesc(UUID monitoredApiId);

    Page<ApiHealthLog> findByMonitoredApi_IdOrderByCheckedAtDesc(UUID monitoredApiId, Pageable pageable);

    List<ApiHealthLog> findTop10ByMonitoredApi_IdOrderByCheckedAtDesc(UUID monitoredApiId);

    Optional<ApiHealthLog> findFirstByMonitoredApi_IdOrderByCheckedAtDesc(UUID monitoredApiId);

    List<ApiHealthLog> findByCheckedAtAfter(Instant checkedAt);

    long countByMonitoredApi_IdAndAvailabilityStatusNotAndCheckedAtAfter(
            UUID monitoredApiId,
            AvailabilityStatus availabilityStatus,
            Instant checkedAt);

    long countByMonitoredApi_IdAndStatusCodeGreaterThanEqualAndCheckedAtAfter(
            UUID monitoredApiId,
            int statusCode,
            Instant checkedAt);

    long countByMonitoredApi_IdAndTimeoutEventTrueAndCheckedAtAfter(UUID monitoredApiId, Instant checkedAt);

    @Query("""
            select avg(log.latencyMs) from ApiHealthLog log
            where log.monitoredApi.id = :monitoredApiId and log.checkedAt >= :since
            """)
    Double averageLatencySince(@Param("monitoredApiId") UUID monitoredApiId, @Param("since") Instant since);

    @Query("""
            select count(log) from ApiHealthLog log
            where log.monitoredApi.id = :monitoredApiId and log.checkedAt >= :since
            """)
    long countChecksSince(@Param("monitoredApiId") UUID monitoredApiId, @Param("since") Instant since);

    @Query("""
            select count(log) from ApiHealthLog log
            where log.monitoredApi.id = :monitoredApiId and log.healthy = true and log.checkedAt >= :since
            """)
    long countHealthySince(@Param("monitoredApiId") UUID monitoredApiId, @Param("since") Instant since);
}
