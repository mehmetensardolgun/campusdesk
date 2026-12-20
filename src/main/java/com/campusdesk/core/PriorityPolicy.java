package com.campusdesk.core;

public final class PriorityPolicy {
    // DT-1 scores: impact + urgency, with LOW=0, MEDIUM=1, HIGH=2.
    private static final int P1_MIN_SCORE = 4;
    private static final int P2_SCORE = 3;
    private static final int P3_SCORE = 2;

    private PriorityPolicy() {}

    public static Priority derive(Level impact, Level urgency) {
        int score = impact.ordinal() + urgency.ordinal();
        if (score >= P1_MIN_SCORE) return Priority.P1;
        if (score == P2_SCORE) return Priority.P2;
        if (score == P3_SCORE) return Priority.P3;
        return Priority.P4;
    }
}