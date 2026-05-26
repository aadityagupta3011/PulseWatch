package com.pulsewatch.api.dto.realtime;

import com.pulsewatch.api.entity.AlertChannel;
import java.time.Instant;
import java.util.UUID;

public record AlertEvent(
        UUID alertId,
        UUID incidentId,
        AlertChannel channel,
        String message,
        Instant createdAt) {
}
