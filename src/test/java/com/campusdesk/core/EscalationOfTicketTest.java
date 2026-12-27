package com.campusdesk.core;

import com.campusdesk.testutil.Fixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** SR-16 (CHG-01, CHG-02): applying the escalation to a P3 ticket whose first response is due 8 h after T0. */
class EscalationOfTicketTest {
    private static final Instant DUE = Fixtures.T0.plus(Duration.ofHours(8));
    private static final Instant FIRST_STEP = DUE.plus(Duration.ofHours(4)).plusSeconds(1);
    private static final Instant SECOND_STEP = FIRST_STEP.plus(Duration.ofHours(2));

    private static Ticket ticketIn(TicketStatus status) {
        return Fixtures.ticketIn("T-1", status, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0);
    }

    private static TicketEvent escalated(Instant at, String note) {
        return new TicketEvent("ESCALATED", at, "SYSTEM", TicketStatus.ASSIGNED, TicketStatus.ASSIGNED, note);
    }

    @Test
    void firstStepRaisesThePriorityAndIsRecorded() {
        Ticket ticket = ticketIn(TicketStatus.ASSIGNED);
        assertTrue(EscalationPolicy.escalateIfDue(ticket, FIRST_STEP));
        assertEquals(Priority.P2, ticket.getPriority());
        assertEquals(1, ticket.getVersion());
        assertEquals(List.of(escalated(FIRST_STEP, "priority P3 to P2")), ticket.getEvents());
    }

    @Test
    void exactlyAtTheThresholdNothingChanges() {
        Ticket ticket = ticketIn(TicketStatus.ASSIGNED);
        assertFalse(EscalationPolicy.escalateIfDue(ticket, FIRST_STEP.minusSeconds(1)));
        assertEquals(Priority.P3, ticket.getPriority());
        assertEquals(List.of(), ticket.getEvents());
    }

    @Test
    void secondRunAtTheSameTimeChangesNothing() {
        Ticket ticket = ticketIn(TicketStatus.ASSIGNED);
        EscalationPolicy.escalateIfDue(ticket, FIRST_STEP);
        assertFalse(EscalationPolicy.escalateIfDue(ticket, FIRST_STEP));
        assertEquals(Priority.P2, ticket.getPriority());
        assertEquals(1, ticket.getEvents().size());
    }

    @Test
    void missedStepsAreMadeUpForInOneRun() {
        Ticket ticket = ticketIn(TicketStatus.ASSIGNED);
        EscalationPolicy.escalateIfDue(ticket, SECOND_STEP);
        assertEquals(Priority.P1, ticket.getPriority());
        assertEquals(List.of(escalated(SECOND_STEP, "priority P3 to P2"), escalated(SECOND_STEP, "priority P2 to P1")),
                ticket.getEvents());
    }

    @Test
    void p1IsTheHighestLevel() {
        Ticket ticket = ticketIn(TicketStatus.ASSIGNED);
        EscalationPolicy.escalateIfDue(ticket, SECOND_STEP);
        assertFalse(EscalationPolicy.escalateIfDue(ticket, SECOND_STEP.plus(Duration.ofDays(3))));
        assertEquals(Priority.P1, ticket.getPriority());
        assertEquals(2, ticket.getEvents().size());
    }

    @Test
    void unassignedTicketIsEscalatedToo() {
        Ticket ticket = ticketIn(TicketStatus.NEW);
        assertTrue(EscalationPolicy.escalateIfDue(ticket, FIRST_STEP));
        assertEquals(Priority.P2, ticket.getPriority());
    }

    @Test
    void deadlinesStayAsTheyWere() {
        Ticket ticket = ticketIn(TicketStatus.ASSIGNED);
        Instant resolutionDue = ticket.getResolutionDue();
        assertTrue(EscalationPolicy.escalateIfDue(ticket, SECOND_STEP));
        assertEquals(DUE, ticket.getFirstResponseDue());
        assertEquals(resolutionDue, ticket.getResolutionDue());
    }

    @ParameterizedTest
    @EnumSource(value = TicketStatus.class, names = {"NEW", "ASSIGNED"}, mode = EnumSource.Mode.EXCLUDE)
    void ticketInAnotherStatusIsNotEscalated(TicketStatus status) {
        Ticket ticket = ticketIn(status);
        assertFalse(EscalationPolicy.escalateIfDue(ticket, SECOND_STEP));
        assertEquals(Priority.P3, ticket.getPriority());
    }
}
