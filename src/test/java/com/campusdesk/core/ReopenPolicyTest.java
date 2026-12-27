package com.campusdesk.core;

import com.campusdesk.testutil.Fixtures;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** SR-09: a resolved ticket can be reopened within 72 h and at most twice. */
class ReopenPolicyTest {
    private static final Instant RESOLVED_AT = Fixtures.T0;
    private static final Instant LAST_MOMENT = RESOLVED_AT.plus(Duration.ofHours(72));

    private static Ticket resolvedTicket(int reopenCount) {
        Ticket ticket = Fixtures.ticketIn("T-1", TicketStatus.RESOLVED, Fixtures.REQ1, Fixtures.AGT1,
                RESOLVED_AT.minus(Duration.ofHours(5)));
        ticket.setResolvedAt(RESOLVED_AT);
        ticket.setReopenCount(reopenCount);
        return ticket;
    }

    private static void assertRejected(int reopenCount, Instant now) {
        Ticket ticket = resolvedTicket(reopenCount);
        DeskException e = assertThrows(DeskException.class, () -> ReopenPolicy.require(ticket, now));
        assertEquals(ErrorCode.REOPEN_NOT_ALLOWED, e.getCode());
    }

    @Test
    void reopeningTheNextDayIsAllowed() {
        assertDoesNotThrow(() -> ReopenPolicy.require(resolvedTicket(0), RESOLVED_AT.plus(Duration.ofHours(24))));
    }

    @Test
    void exactly72HoursIsStillAllowed() {
        assertDoesNotThrow(() -> ReopenPolicy.require(resolvedTicket(0), LAST_MOMENT));
    }

    @Test
    void oneSecondAfter72HoursIsTooLate() {
        assertRejected(0, LAST_MOMENT.plusSeconds(1));
    }

    @Test
    void secondReopeningIsAllowed() {
        assertDoesNotThrow(() -> ReopenPolicy.require(resolvedTicket(1), RESOLVED_AT.plus(Duration.ofHours(1))));
    }

    @Test
    void thirdReopeningIsRejected() {
        assertRejected(2, RESOLVED_AT.plus(Duration.ofHours(1)));
    }
}
