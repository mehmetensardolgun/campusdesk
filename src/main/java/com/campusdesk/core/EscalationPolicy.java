package com.campusdesk.core;

import java.time.Duration;
import java.time.Instant;

public final class EscalationPolicy {
    /** SR-16: the first step comes after this time has passed since the first-response deadline. */
    private static final Duration FIRST_WAIT = Duration.ofHours(24);
    /** SR-16: after the first step there is one more step every two hours. */
    private static final Duration STEP = Duration.ofHours(2);

    private EscalationPolicy() {}

    public static int stepsDue(Instant firstResponseDue, Instant now) {
        Duration late = Duration.between(firstResponseDue.plus(FIRST_WAIT), now);
        if (late.isNegative() || late.isZero()) {
            return 0;
        }
        long stepNanos = STEP.toNanos();
        return (int) ((late.toNanos() + stepNanos - 1) / stepNanos);
    }

    public static Priority raise(Priority priority) {
        return priority == Priority.P1 ? priority : Priority.values()[priority.ordinal() - 1];
    }

    /**
     * Raises the priority by the steps that are due and not done yet. The steps already done are counted in the history,
     * so a second run changes nothing and missed runs are made up for. Returns whether the ticket was changed.
     */
    public static boolean escalateIfDue(Ticket ticket, Instant now) {
        return false; // Stub for the RED step.
    }
}
