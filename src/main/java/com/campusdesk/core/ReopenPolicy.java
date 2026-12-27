package com.campusdesk.core;

import java.time.Instant;

/** SR-09: limits for reopening a resolved ticket. */
public final class ReopenPolicy {
    private ReopenPolicy() {}

    public static void require(Ticket ticket, Instant now) {
        // Stub for the RED step: nothing is rejected yet.
    }
}
