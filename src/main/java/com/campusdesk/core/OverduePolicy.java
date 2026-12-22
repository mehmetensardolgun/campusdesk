package com.campusdesk.core;

import java.time.Instant;

/** SR-11: a ticket is overdue strictly after a missed SLA deadline; exactly at the deadline it is not. */
public final class OverduePolicy {
    private OverduePolicy() {}

    public static boolean isOverdue(Ticket ticket, Instant now) {
        return ticket.getStatus().isOpenForSla()
                && (missedFirstResponse(ticket, now) || missedResolution(ticket, now));
    }

    private static boolean missedFirstResponse(Ticket ticket, Instant now) {
        return ticket.getFirstResponseAt() == null && now.isAfter(ticket.getFirstResponseDue());
    }

    private static boolean missedResolution(Ticket ticket, Instant now) {
        return now.isAfter(ticket.getResolutionDue());
    }
}
