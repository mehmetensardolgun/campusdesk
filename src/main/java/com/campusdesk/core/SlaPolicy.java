package com.campusdesk.core;

import java.time.Duration;

/** SLA targets from DT-1 (calendar hours): first response and resolution per priority. */
public final class SlaPolicy {
    private SlaPolicy() {}

    public static Duration firstResponse(Priority priority) {
        return switch (priority) {
            case P1 -> hours(1);
            case P2 -> hours(4);
            case P3 -> hours(8);
            case P4 -> hours(24);
        };
    }

    public static Duration resolution(Priority priority) {
        return switch (priority) {
            case P1 -> hours(4);
            case P2 -> hours(24);
            case P3 -> hours(72);
            case P4 -> hours(120);
        };
    }

    private static Duration hours(long count) {
        return Duration.ofHours(count);
    }
}