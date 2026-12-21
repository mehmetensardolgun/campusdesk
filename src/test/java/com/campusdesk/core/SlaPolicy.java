package com.campusdesk.core;

import java.time.Duration;

public final class SlaPolicy {
    private SlaPolicy() {}

    public static Duration firstResponse(Priority priority) {
        return switch (priority) {
            case P1 -> Duration.ofHours(1);
            case P2 -> Duration.ofHours(4);
            case P3 -> Duration.ofHours(8);
            case P4 -> Duration.ofHours(24);
        };
    }

    public static Duration resolution(Priority priority) {
        return switch (priority) {
            case P1 -> Duration.ofHours(4);
            case P2 -> Duration.ofHours(24);
            case P3 -> Duration.ofHours(72);
            case P4 -> Duration.ofHours(120);
        };
    }
}