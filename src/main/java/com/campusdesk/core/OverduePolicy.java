package com.campusdesk.core;

import java.time.Instant;

/** SR-11: decides whether a ticket has missed one of its SLA deadlines. */
public final class OverduePolicy {
    private OverduePolicy() {}

    public static boolean isOverdue(Ticket ticket, Instant now) {
        if (!ticket.getStatus().isOpenForSla()) {
            return false;
        }
        if (ticket.getFirstResponseAt() == null && now.isAfter(ticket.getFirstResponseDue())) {
            return true;
        }
        return now.isAfter(ticket.getResolutionDue());
    }
}
