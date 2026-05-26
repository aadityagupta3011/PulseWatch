package com.pulsewatch.api.service;

import com.pulsewatch.api.config.AiProperties;
import com.pulsewatch.api.dto.ai.AiIncidentAnalysisRequest;
import com.pulsewatch.api.dto.ai.AiLogSignal;
import com.pulsewatch.api.entity.AiAnalysisJob;
import com.pulsewatch.api.entity.AiJobStatus;
import com.pulsewatch.api.entity.ApiHealthLog;
import com.pulsewatch.api.entity.Incident;
import com.pulsewatch.api.repository.AiAnalysisJobRepository;
import com.pulsewatch.api.repository.ApiHealthLogRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiAnalysisJobProcessor {

    private final AiProperties aiProperties;
    private final AiAnalysisJobRepository jobRepository;
    private final ApiHealthLogRepository healthLogRepository;
    private final AiAnalysisClient analysisClient;
    private final AiInsightService insightService;
    private final RealtimeEventPublisher realtimeEventPublisher;
    private final ExecutorService monitoringExecutorService;

    @Scheduled(fixedDelayString = "${pulsewatch.ai.job-interval-ms}")
    public void processPendingJobs() {
        List<AiAnalysisJob> jobs = jobRepository.findByStatusOrderByCreatedAtAsc(
                AiJobStatus.PENDING,
                PageRequest.of(0, Math.max(1, aiProperties.jobBatchSize())));
        jobs.forEach(job -> monitoringExecutorService.submit(() -> processSafely(job.getId())));
    }

    private void processSafely(UUID jobId) {
        try {
            process(jobId);
        } catch (Exception ex) {
            log.error("AI analysis job failed: jobId={}", jobId, ex);
            markFailed(jobId, ex.getMessage());
        }
    }

    @Transactional
    public void process(UUID jobId) {
        AiAnalysisJob job = jobRepository.findById(jobId).orElseThrow();
        if (job.getStatus() != AiJobStatus.PENDING) {
            return;
        }
        job.setStatus(AiJobStatus.PROCESSING);
        job.setAttempts(job.getAttempts() + 1);
        job.setStartedAt(Instant.now());

        Incident incident = job.getIncident();
        AiIncidentAnalysisRequest request = buildRequest(incident);
        var response = analysisClient.analyzeIncident(request);
        var insight = insightService.upsertInsight(incident, response);

        incident.setAiSummary(response.summary());
        incident.setSeverity(response.severity());
        job.setStatus(AiJobStatus.COMPLETED);
        job.setCompletedAt(Instant.now());
        realtimeEventPublisher.publishAiInsight(insight);
    }

    @Transactional
    public void markFailed(UUID jobId, String message) {
        jobRepository.findById(jobId).ifPresent(job -> {
            job.setErrorMessage(message);
            job.setStatus(job.getAttempts() >= 3 ? AiJobStatus.FAILED : AiJobStatus.PENDING);
        });
    }

    private AiIncidentAnalysisRequest buildRequest(Incident incident) {
        List<AiLogSignal> signals = healthLogRepository
                .findTop10ByMonitoredApi_IdOrderByCheckedAtDesc(incident.getMonitoredApi().getId())
                .stream()
                .map(this::toSignal)
                .toList();
        return new AiIncidentAnalysisRequest(
                incident.getId(),
                incident.getMonitoredApi().getId(),
                incident.getMonitoredApi().getName(),
                incident.getMonitoredApi().getUrl(),
                incident.getMonitoredApi().getEnvironment(),
                incident.getSeverity(),
                incident.getTitle(),
                incident.getDescription(),
                incident.getStartedAt(),
                signals);
    }

    private AiLogSignal toSignal(ApiHealthLog log) {
        return new AiLogSignal(
                log.getCheckedAt(),
                log.getStatusCode(),
                log.isHealthy(),
                log.getAvailabilityStatus(),
                log.getFailureType(),
                log.isTimeoutEvent(),
                log.getLatencyMs(),
                log.getErrorMessage());
    }
}
