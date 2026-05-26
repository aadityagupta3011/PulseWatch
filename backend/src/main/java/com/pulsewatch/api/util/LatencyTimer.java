package com.pulsewatch.api.util;

import java.time.Duration;
import java.time.Instant;

public final class LatencyTimer {

    private final Instant startedAt;

    private LatencyTimer() {
        this.startedAt = Instant.now();
    }

    public static LatencyTimer start() {
        return new LatencyTimer();
    }

    public long elapsedMillis() {
        return Duration.between(startedAt, Instant.now()).toMillis();
    }
}
