package com.campusdesk;

import java.time.Duration;

/** Runs a task again and again while the program is running. */
final class Timer {
    private Timer() {}

    static Timer start(Runnable task, Duration interval) {
        return new Timer(); // Stub for the RED step: the task is never run.
    }

    void stop() { }
}
