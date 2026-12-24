package com.campusdesk.service;

import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketEvent;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.core.TransitionPolicy;
import java.time.Clock;
import java.time.Instant;

/** Application service. First version: C05 (SR-05). */
public class TicketService {

    private final TicketRepository repo;
    private final UserDirectory users;
    private final Clock clock;

    public TicketService(TicketRepository repo, UserDirectory users, Clock clock) {
        this.repo = repo;
        this.users = users;
        this.clock = clock;
    }

    /** SR-05: only the assigned agent may move an ASSIGNED ticket to IN_PROGRESS. */
    public Ticket startWork(String callerId, String ticketId, long expectedVersion) {
        Ticket ticket = load(ticketId);
        requireAssignee(ticket, callerId);
        if (ticket.getStatus() != TicketStatus.ASSIGNED) {
            throw new DeskException(ErrorCode.INVALID_TRANSITION,
                    "work can only be started on an ASSIGNED ticket, not on " + ticket.getStatus());
        }
        TransitionPolicy.require(ticket.getStatus(), TicketStatus.IN_PROGRESS);

        Instant now = clock.instant();
        if (ticket.getFirstResponseAt() == null) {
            ticket.setFirstResponseAt(now);
        }
        recordChange(ticket, now, callerId, TicketStatus.IN_PROGRESS, null);
        return repo.save(ticket);
    }
    /** SR-06: first version is a deliberately wrong stub (RED). */
    public Ticket assign(String callerId, String ticketId, String assigneeId, long expectedVersion) {
        return repo.findById(ticketId).orElse(null);
    }
    private Ticket load(String ticketId) {
        return repo.findById(ticketId)
                .orElseThrow(() -> new DeskException(ErrorCode.NOT_FOUND, "ticket " + ticketId + " not found"));
    }

    private static void requireAssignee(Ticket ticket, String callerId) {
        if (callerId == null || !callerId.equals(ticket.getAssigneeId())) {
            throw new DeskException(ErrorCode.FORBIDDEN, "only the assigned agent can act on this ticket");
        }
    }

    /** Applies a successful state change: new status, version + 1 and one audit event (SR-13). */
    private void recordChange(Ticket ticket, Instant at, String actorId, TicketStatus to, String note) {
        TicketStatus from = ticket.getStatus();
        ticket.setStatus(to);
        ticket.setVersion(ticket.getVersion() + 1);
        ticket.addEvent(new TicketEvent("STATUS_CHANGE", at, actorId, from, to, note));
    }
}