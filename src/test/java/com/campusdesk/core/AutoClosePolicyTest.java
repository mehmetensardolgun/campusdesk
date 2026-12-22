package com.campusdesk.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.campusdesk.testutil.Fixtures;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class AutoClosePolicyTest {

    private static final Instant RESOLVED_AT = Fixtures.T0;
    private static final Instant WINDOW_END = RESOLVED_AT.plus(Duration.ofHours(72));
    private static final Instant ONE_SECOND_LATE = WINDOW_END.plusSeconds(1);

    private static Ticket ticketIn(TicketStatus status) {
        Ticket t = Fixtures.ticketIn("T-0001", status, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0);
        t.setResolvedAt(RESOLVED_AT);
        return t;
    }

    private static void assertUnchanged(TicketStatus expected, Ticket t) {
        assertEquals(expected, t.getStatus());
        assertEquals(0, t.getVersion());
        assertEquals(List.of(), t.getEvents());
    }

    @Test
    void staysResolvedExactlyAt72Hours() {
        Ticket t = ticketIn(TicketStatus.RESOLVED);
        assertFalse(AutoClosePolicy.closeIfDue(t, WINDOW_END));
        assertUnchanged(TicketStatus.RESOLVED, t);
    }

    @Test
    void closesOneSecondAfter72Hours() {
        Ticket t = ticketIn(TicketStatus.RESOLVED);
        assertTrue(AutoClosePolicy.closeIfDue(t, ONE_SECOND_LATE));
        assertEquals(TicketStatus.CLOSED, t.getStatus());
    }

    @Test
    void closingIsRecordedAsEventBySystem() {
        Ticket t = ticketIn(TicketStatus.RESOLVED);
        AutoClosePolicy.closeIfDue(t, ONE_SECOND_LATE);
        TicketEvent expected = new TicketEvent("STATUS_CHANGE", ONE_SECOND_LATE, "SYSTEM",
                TicketStatus.RESOLVED, TicketStatus.CLOSED, "Closed automatically 72 h after resolution");
        assertEquals(List.of(expected), t.getEvents());
    }

    @Test
    void closingIncrementsVersion() {
        Ticket t = ticketIn(TicketStatus.RESOLVED);
        AutoClosePolicy.closeIfDue(t, ONE_SECOND_LATE);
        assertEquals(1, t.getVersion());
    }

    @Test
    void secondRunDoesNothing() {
        Ticket t = ticketIn(TicketStatus.RESOLVED);
        assertTrue(AutoClosePolicy.closeIfDue(t, ONE_SECOND_LATE));
        assertFalse(AutoClosePolicy.closeIfDue(t, ONE_SECOND_LATE.plusSeconds(1)));
        assertEquals(1, t.getEvents().size());
    }

    @ParameterizedTest
    @EnumSource(names = {"NEW", "ASSIGNED", "IN_PROGRESS", "WAITING_FOR_REQUESTER", "CLOSED", "CANCELLED"})
    void ticketInAnyOtherStatusIsNotTouched(TicketStatus status) {
        Ticket t = ticketIn(status);
        assertFalse(AutoClosePolicy.closeIfDue(t, ONE_SECOND_LATE));
        assertUnchanged(status, t);
    }
}
