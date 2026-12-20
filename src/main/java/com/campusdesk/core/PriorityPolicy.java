package com.campusdesk.core;

public final class PriorityPolicy {
    private PriorityPolicy() {}

    public static Priority derive(Level impact, Level urgency) {
        // DT-1: score = impact + urgency (LOW=0, MEDIUM=1, HIGH=2)
        int score = impact.ordinal() + urgency.ordinal();
        if (score >= 4) return Priority.P1;
        if (score == 3) return Priority.P2;
        if (score == 2) return Priority.P3;
        return Priority.P4;
    }
}