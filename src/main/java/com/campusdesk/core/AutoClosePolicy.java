package com.campusdesk.core;

import java.time.Duration;
import java.time.Instant;

/** SR-10: closes a RESOLVED ticket automatically strictly after 72 h; at exactly 72 h it stays RESOLVED. */
public final class AutoClosePolicy {
    private static final Duration AUTO_CLOSE_AFTER = Duration.ofHours(72);
    private static final String SYSTEM_ACTOR = "SYSTEM";

    private AutoClosePolicy() {}

    /** Closes the ticket if it is due and returns whether it was closed. */
    public static boolean closeIfDue(Ticket ticket, Instant now) {
        if (!isDue(ticket, now)) {
            return false;
        }
        ticket.setStatus(TicketStatus.CLOSED);
        ticket.setVersion(ticket.getVersion() + 1);
        ticket.addEvent(new TicketEvent("STATUS_CHANGE", now, SYSTEM_ACTOR, TicketStatus.RESOLVED,
                TicketStatus.CLOSED, "Closed automatically 72 h after resolution"));
        return true;
    }

    private static boolean isDue(Ticket ticket, Instant now) {
        return ticket.getStatus() == TicketStatus.RESOLVED
                && now.isAfter(ticket.getResolvedAt().plus(AUTO_CLOSE_AFTER));
    }
}
