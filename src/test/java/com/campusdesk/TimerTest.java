package com.campusdesk;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The timer that starts the time-based rules (SR-10, SR-11, SR-16) while the program is running. */
class TimerTest {
    private static final Duration SHORT = Duration.ofMillis(10);

    private final CountDownLatch threeRuns = new CountDownLatch(3);
    private Timer timer;

    @AfterEach
    void stopTimer() {
        timer.stop();
    }

    @Test
    void theTaskRunsAgainAndAgain() throws InterruptedException {
        timer = Timer.start(threeRuns::countDown, SHORT);
        assertTrue(threeRuns.await(5, TimeUnit.SECONDS), "fewer than three runs");
    }

    @Test
    void aFailedRunDoesNotStopTheNextOnes() throws InterruptedException {
        timer = Timer.start(() -> {
            threeRuns.countDown();
            throw new IllegalStateException("storage is broken");
        }, SHORT);
        assertTrue(threeRuns.await(5, TimeUnit.SECONDS), "fewer than three runs");
    }
}
