package com.campusdesk.core;

import java.time.Duration;
import java.time.Instant;

/** SR-10: closes a RESOLVED ticket automatically when the reopen window of 72 h has passed. */
public final class AutoClosePolicy {
    private AutoClosePolicy() {}

    /** Closes the ticket if it is due and returns whether it was closed. */
    public static boolean closeIfDue(Ticket ticket, Instant now) {
        if (ticket.getStatus() != TicketStatus.RESOLVED
                || !now.isAfter(ticket.getResolvedAt().plus(Duration.ofHours(72)))) {
            return false;
        }
        ticket.setStatus(TicketStatus.CLOSED);
        ticket.setVersion(ticket.getVersion() + 1);
        ticket.addEvent(new TicketEvent("STATUS_CHANGE", now, "SYSTEM", TicketStatus.RESOLVED,
                TicketStatus.CLOSED, "Closed automatically 72 h after resolution"));
        return true;
    }
}
