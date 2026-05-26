package com.pulsewatch.api.service;

import com.pulsewatch.api.entity.AiAnalysisJob;
import com.pulsewatch.api.entity.AiJobStatus;
import com.pulsewatch.api.entity.Incident;
import com.pulsewatch.api.repository.AiAnalysisJobRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiAnalysisQueueService {

    private static final String REDIS_QUEUE = "ai:analysis:queue";

    private final AiAnalysisJobRepository jobRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    @Transactional
    public void enqueueIncident(Incident incident) {
        boolean alreadyQueued = jobRepository.existsByIncident_IdAndStatusIn(
                incident.getId(),
                List.of(AiJobStatus.PENDING, AiJobStatus.PROCESSING));
        if (alreadyQueued) {
            return;
        }

        AiAnalysisJob job = new AiAnalysisJob();
        job.setIncident(incident);
        AiAnalysisJob saved = jobRepository.save(job);
        redisTemplate.opsForList().rightPush(REDIS_QUEUE, saved.getId().toString());
        log.info("Queued AI analysis job {} for incident {}", saved.getId(), incident.getId());
    }
}
