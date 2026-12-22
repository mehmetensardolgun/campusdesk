package com.campusdesk.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.campusdesk.testutil.Fixtures;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class OverduePolicyTest {

    // SR-11 example: P2 created 09:00, first response due 13:00, resolution due next day 09:00.
    private static final Instant FIRST_RESPONSE_DUE = Fixtures.T0.plus(Duration.ofHours(4));
    private static final Instant RESOLUTION_DUE = Fixtures.T0.plus(Duration.ofHours(24));

    private static Ticket p2Ticket(TicketStatus status) {
        Ticket t = Fixtures.ticketIn("T-0001", status, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0);
        t.setPriority(Priority.P2);
        t.setFirstResponseDue(FIRST_RESPONSE_DUE);
        t.setResolutionDue(RESOLUTION_DUE);
        return t;
    }

    private static Ticket respondedP2Ticket() {
        Ticket t = p2Ticket(TicketStatus.IN_PROGRESS);
        t.setFirstResponseAt(Fixtures.T0.plus(Duration.ofHours(1)));
        return t;
    }

    @Test
    void notOverdueExactlyAtFirstResponseDeadline() {
        assertFalse(OverduePolicy.isOverdue(p2Ticket(TicketStatus.ASSIGNED), FIRST_RESPONSE_DUE));
    }

    @Test
    void overdueOneSecondAfterFirstResponseDeadline() {
        assertTrue(OverduePolicy.isOverdue(p2Ticket(TicketStatus.ASSIGNED), FIRST_RESPONSE_DUE.plusSeconds(1)));
    }

    @Test
    void respondedTicketIgnoresFirstResponseDeadline() {
        assertFalse(OverduePolicy.isOverdue(respondedP2Ticket(), FIRST_RESPONSE_DUE.plusSeconds(1)));
    }

    @Test
    void notOverdueExactlyAtResolutionDeadline() {
        assertFalse(OverduePolicy.isOverdue(respondedP2Ticket(), RESOLUTION_DUE));
    }

    @Test
    void overdueOneSecondAfterResolutionDeadline() {
        assertTrue(OverduePolicy.isOverdue(respondedP2Ticket(), RESOLUTION_DUE.plusSeconds(1)));
    }

    @ParameterizedTest
    @EnumSource(names = {"NEW", "ASSIGNED", "IN_PROGRESS", "WAITING_FOR_REQUESTER"})
    void everyOpenStatusCanBecomeOverdue(TicketStatus status) {
        assertTrue(OverduePolicy.isOverdue(p2Ticket(status), RESOLUTION_DUE.plusSeconds(1)));
    }

    @ParameterizedTest
    @EnumSource(names = {"RESOLVED", "CLOSED", "CANCELLED"})
    void finishedTicketIsNeverOverdue(TicketStatus status) {
        assertFalse(OverduePolicy.isOverdue(p2Ticket(status), RESOLUTION_DUE.plusSeconds(1)));
    }

    @Test
    void checkingDoesNotChangePriority() {
        Ticket t = p2Ticket(TicketStatus.ASSIGNED);
        assertTrue(OverduePolicy.isOverdue(t, FIRST_RESPONSE_DUE.plusSeconds(1)));
        assertEquals(Priority.P2, t.getPriority());
    }
}
