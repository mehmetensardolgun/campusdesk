package com.campusdesk;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/** Runs a task again and again while the program is running. The first run is at once, so missed runs are made up for. */
final class Timer {
    private static final Logger LOGGER = Logger.getLogger(Timer.class.getName());

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    private Timer() {}

    static Timer start(Runnable task, Duration interval) {
        Timer timer = new Timer();
        timer.executor.scheduleWithFixedDelay(() -> runSafely(task), 0, interval.toMillis(), TimeUnit.MILLISECONDS);
        return timer;
    }

    void stop() {
        executor.shutdownNow();
    }

    /** The executor would never run the task again after an exception. */
    private static void runSafely(Runnable task) {
        try {
            task.run();
        } catch (RuntimeException e) {
            // Only the type is logged: the message of an exception may contain ticket content (SR-18).
            LOGGER.severe("timed run failed: " + e.getClass().getName());
        }
    }
}
