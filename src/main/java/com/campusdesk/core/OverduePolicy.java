package com.campusdesk.core;

import java.time.Instant;

/** SR-11: decides whether a ticket has missed one of its SLA deadlines. */
public final class OverduePolicy {
    private OverduePolicy() {}

    public static boolean isOverdue(Ticket ticket, Instant now) {
        return false; // RED stub (C09): the rule is not implemented yet
    }
}
