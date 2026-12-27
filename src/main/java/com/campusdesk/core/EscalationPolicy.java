package com.campusdesk.core;

import java.time.Duration;
import java.time.Instant;

public final class EscalationPolicy {
    /** SR-16, CHG-02: the first step comes after this time has passed since the first-response deadline. */
    private static final Duration FIRST_WAIT = Duration.ofHours(4);
    /** SR-16: after the first step there is one more step every two hours. */
    private static final Duration STEP = Duration.ofHours(2);
    private static final String EVENT_TYPE = "ESCALATED";
    private static final String SYSTEM_ACTOR = "SYSTEM";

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
        if (!isWaitingForFirstResponse(ticket)) {
            return false;
        }
        long done = ticket.getEvents().stream().filter(e -> e.type().equals(EVENT_TYPE)).count();
        long open = stepsDue(ticket.getFirstResponseDue(), now) - done;
        boolean changed = false;
        while (open > 0 && ticket.getPriority() != Priority.P1) {
            raiseByOneStep(ticket, now);
            open--;
            changed = true;
        }
        return changed;
    }

    private static boolean isWaitingForFirstResponse(Ticket ticket) {
        boolean notStarted = ticket.getStatus() == TicketStatus.NEW || ticket.getStatus() == TicketStatus.ASSIGNED;
        return notStarted && ticket.getFirstResponseAt() == null;
    }

    private static void raiseByOneStep(Ticket ticket, Instant now) {
        Priority from = ticket.getPriority();
        ticket.setPriority(raise(from));
        ticket.setVersion(ticket.getVersion() + 1);
        ticket.addEvent(new TicketEvent(EVENT_TYPE, now, SYSTEM_ACTOR, ticket.getStatus(), ticket.getStatus(),
                "priority " + from + " to " + ticket.getPriority()));
    }
}
