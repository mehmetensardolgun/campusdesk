package com.campusdesk.core;

import java.time.Duration;

public final class SlaPolicy {
    private SlaPolicy() {}

    public static Duration firstResponse(Priority priority) {
        return Duration.ZERO; // stub for the RED step
    }

    public static Duration resolution(Priority priority) {
        return Duration.ZERO; // stub for the RED step
    }
}