package com.campusdesk.service;

import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;
import com.campusdesk.core.Role;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketEvent;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.core.TransitionPolicy;
import com.campusdesk.core.User;
import java.time.Clock;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;
import com.campusdesk.core.Priority;
import com.campusdesk.core.PriorityPolicy;
import com.campusdesk.core.SlaPolicy;
import java.util.List;
import com.campusdesk.core.AutoClosePolicy;
import com.campusdesk.core.EscalationPolicy;
import com.campusdesk.core.DashboardStats;
import com.campusdesk.core.OverduePolicy;
import com.campusdesk.core.ReopenPolicy;
/** Application service. C05 (SR-05) and C06 (SR-06). */
public class TicketService {

    private static final Set<TicketStatus> ASSIGNABLE =
            EnumSet.of(TicketStatus.NEW, TicketStatus.ASSIGNED, TicketStatus.IN_PROGRESS);
    /** SR-06, assumption A-03: an agent holds at most this many active tickets. */
    private static final int MAX_ACTIVE_TICKETS = 5;    /** SR-07: the resolution note needs at least this many characters after trimming. */
    private static final int MIN_NOTE_LENGTH = 10;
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

    /** SR-06 and FS-1: a supervisor assigns or reassigns a ticket to an agent with fewer than 5 active tickets. */
    public Ticket assign(String callerId, String ticketId, String assigneeId, long expectedVersion) {
        Ticket ticket = load(ticketId);
        requireSupervisor(callerId);
        if (!ASSIGNABLE.contains(ticket.getStatus())) {
            throw new DeskException(ErrorCode.INVALID_TRANSITION,
                    "a ticket in status " + ticket.getStatus() + " cannot be assigned");
        }
        users.find(assigneeId).filter(u -> u.role() == Role.AGENT)
                .orElseThrow(() -> new DeskException(ErrorCode.VALIDATION_ERROR, "the assignee must be an agent"));

        boolean sameAgentHoldsIt = assigneeId.equals(ticket.getAssigneeId()) && ticket.getStatus().countsForWorkload();
        long active = repo.countActiveAssignedTo(assigneeId) - (sameAgentHoldsIt ? 1 : 0);
        if (active >= MAX_ACTIVE_TICKETS) {
            throw new DeskException(ErrorCode.WORKLOAD_LIMIT,
                    "the agent already has " + MAX_ACTIVE_TICKETS + " active tickets");        }

        TicketStatus to = ticket.getStatus() == TicketStatus.NEW ? TicketStatus.ASSIGNED : ticket.getStatus();
        ticket.setAssigneeId(assigneeId);
        recordChange(ticket, clock.instant(), callerId, to, "assigned to " + assigneeId);
        return repo.save(ticket);
    }
    /**
     * Creates a ticket for a requester (SR-01, SR-02, SR-03).
     * Check order (PR-1): permission (only a requester), then input validity.
     * The title is stored trimmed. A rejected request saves nothing.
     */
    public Ticket create(String callerId, NewTicket request) {
        requireRequester(callerId);
        TicketValidator.validate(request);
        Instant now = clock.instant();
        Priority priority = PriorityPolicy.derive(request.impact(), request.urgency());
        Ticket ticket = new Ticket(repo.nextId(), request.title().trim(), request.description(),
                request.category(), request.impact(), request.urgency(), priority, callerId, now,
                now.plus(SlaPolicy.firstResponse(priority)), now.plus(SlaPolicy.resolution(priority)));
        ticket.addEvent(new TicketEvent("CREATED", now, callerId, null, TicketStatus.NEW, null));
        return repo.save(ticket);
    }
    public Ticket resolve(String callerId, String ticketId, String note, long expectedVersion) {
        Ticket ticket = load(ticketId);
        requireAssignee(ticket, callerId);
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS) {
            throw new DeskException(ErrorCode.INVALID_TRANSITION, "only an in-progress ticket can be resolved");
        }
        TransitionPolicy.require(ticket.getStatus(), TicketStatus.RESOLVED);
        String trimmedNote = note == null ? "" : note.trim();
        if (trimmedNote.length() < MIN_NOTE_LENGTH) {
            throw new DeskException(ErrorCode.VALIDATION_ERROR, "the resolution note needs at least " + MIN_NOTE_LENGTH + " characters");
        }
        Instant now = clock.instant();
        ticket.setResolvedAt(now);
        ticket.setResolutionNote(trimmedNote);
        recordChange(ticket, now, callerId, TicketStatus.RESOLVED, trimmedNote);
        return repo.save(ticket);
    }
    private void requireRequester(String callerId) {
        boolean isRequester = users.find(callerId).map(u -> u.role() == Role.REQUESTER).orElse(false);
        if (!isRequester) {
            throw new DeskException(ErrorCode.FORBIDDEN, "only a requester can create a ticket");
        }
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

    private void requireSupervisor(String callerId) {
        boolean supervisor = users.find(callerId).map(User::role).filter(r -> r == Role.SUPERVISOR).isPresent();
        if (!supervisor) {
            throw new DeskException(ErrorCode.FORBIDDEN, "only a supervisor can assign tickets");
        }
    }

    /** Applies a successful state change: new status, version + 1 and one audit event (SR-13). */
    private void recordChange(Ticket ticket, Instant at, String actorId, TicketStatus to, String note) {
        TicketStatus from = ticket.getStatus();
        ticket.setStatus(to);
        ticket.setVersion(ticket.getVersion() + 1);
        ticket.addEvent(new TicketEvent("STATUS_CHANGE", at, actorId, from, to, note));
    }
    /**
     * Visibility (C20): a requester sees only their own tickets, an agent or a supervisor sees all.
     * Check order (PR-1): known user, then existence, then permission.
     */
    public Ticket get(String callerId, String ticketId) {
        User caller = requireKnownUser(callerId);
        Ticket ticket = load(ticketId);
        if (!canView(caller, ticket)) {
            throw new DeskException(ErrorCode.FORBIDDEN, "a requester can only see their own tickets");
        }
        return ticket;
    }

    public List<Ticket> list(String callerId) {
        User caller = requireKnownUser(callerId);
        return repo.findAll().stream().filter(t -> canView(caller, t)).toList();
    }

    private User requireKnownUser(String callerId) {
        return users.find(callerId).orElseThrow(() -> new DeskException(ErrorCode.FORBIDDEN, "unknown user"));
    }

    private static boolean canView(User caller, Ticket ticket) {
        return caller.role() != Role.REQUESTER || ticket.getRequesterId().equals(caller.id());
    }
        /**
     * Applies the time-based rules to every ticket, in this order: overdue flag (SR-11),
     * escalation (SR-16), automatic closing (SR-10). Returns how many tickets changed.
     */
    public int runTimedRules() {
        Instant now = clock.instant();
        int changed = 0;
        for (Ticket ticket : repo.findAll()) {
            boolean flagged = flagIfOverdue(ticket, now);
            boolean escalated = EscalationPolicy.escalateIfDue(ticket, now);
            boolean closed = AutoClosePolicy.closeIfDue(ticket, now);
            if (flagged || escalated || closed) {
                repo.save(ticket);
                changed++;
            }
        }
        return changed;
    }

    private static boolean flagIfOverdue(Ticket ticket, Instant now) {
        if (ticket.isOverdueFlagged() || !OverduePolicy.isOverdue(ticket, now)) {
            return false;
        }
        ticket.setOverdueFlagged(true);
        ticket.setVersion(ticket.getVersion() + 1);
        ticket.addEvent(new TicketEvent("OVERDUE_FLAGGED", now, "SYSTEM",
                ticket.getStatus(), ticket.getStatus(), null));
        return true;
    }

    /** SR-14: only agents and supervisors see the dashboard. */
    public DashboardStats dashboard(String callerId) {
        User caller = requireKnownUser(callerId);
        if (caller.role() == Role.REQUESTER) {
            throw new DeskException(ErrorCode.FORBIDDEN, "only agents and supervisors can see the dashboard");
        }
        return DashboardStats.of(repo.findAll(), clock.instant());
    }

    /**
     * SR-09 and FS-2: the requester reopens a resolved ticket within 72 h and at most twice (ReopenPolicy).
     * The ticket loses its resolution time, the old one stays in the history. The deadlines do not change.
     */
    public Ticket reopen(String callerId, String ticketId, long expectedVersion) {
        Ticket ticket = load(ticketId);
        if (!ticket.getRequesterId().equals(callerId)) {
            throw new DeskException(ErrorCode.FORBIDDEN, "only the requester can reopen this ticket");
        }
        if (ticket.getStatus() != TicketStatus.RESOLVED) {
            throw new DeskException(ErrorCode.INVALID_TRANSITION, "only a resolved ticket can be reopened");
        }
        Instant now = clock.instant();
        ReopenPolicy.require(ticket, now);
        ticket.setReopenCount(ticket.getReopenCount() + 1);
        ticket.setResolvedAt(null);
        recordChange(ticket, now, callerId, TicketStatus.IN_PROGRESS, "reopened");
        return repo.save(ticket);
    }
}
