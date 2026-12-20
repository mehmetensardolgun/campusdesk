package com.campusdesk.core;

public final class PriorityPolicy {
    private PriorityPolicy() {}

    public static Priority derive(Level impact, Level urgency) {
        return Priority.P4; // stub for the RED step: deliberately wrong
    }
}