package com.campusdesk.testutil;

import com.campusdesk.core.Category;
import com.campusdesk.core.Level;
import com.campusdesk.core.Priority;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.persistence.InMemoryUserDirectory;
import com.campusdesk.service.NewTicket;
import java.time.Duration;
import java.time.Instant;

public final class Fixtures {
    public static final Instant T0 = Instant.parse("2026-11-02T09:00:00Z");
    public static final String REQ1 = "u-req-1", REQ2 = "u-req-2", AGT1 = "u-agt-1", AGT2 = "u-agt-2", SUP = "u-sup-1";

    private Fixtures() { }

    public static InMemoryUserDirectory users() { return InMemoryUserDirectory.seed(); }

    public static NewTicket newTicket(Level impact, Level urgency) {
        return new NewTicket("Printer on floor 2 is broken", "The printer shows paper jam but there is no paper stuck.",
                Category.HARDWARE, impact, urgency);
    }

    public static NewTicket anyTicket() { return newTicket(Level.MEDIUM, Level.MEDIUM); }

    /** Builds a P3 ticket directly in the given state (arrange step, bypasses the service). */
    public static Ticket ticketIn(String id, TicketStatus status, String requesterId, String assigneeId, Instant created) {
        Ticket t = new Ticket(id, "Fixture ticket " + id, "Fixture description for ticket " + id, Category.SOFTWARE,
                Level.MEDIUM, Level.MEDIUM, Priority.P3, requesterId, created,
                created.plus(Duration.ofHours(8)), created.plus(Duration.ofHours(72)));
        t.setStatus(status);
        t.setAssigneeId(assigneeId);
        return t;
    }
}
