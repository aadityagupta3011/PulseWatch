package com.pulsewatch.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsewatch.api.util.LatencyTimer;
import org.junit.jupiter.api.Test;

class PulseWatchApplicationTests {

    @Test
    void latencyTimerMeasuresElapsedTime() {
        LatencyTimer timer = LatencyTimer.start();
        assertThat(timer.elapsedMillis()).isGreaterThanOrEqualTo(0);
    }
}
