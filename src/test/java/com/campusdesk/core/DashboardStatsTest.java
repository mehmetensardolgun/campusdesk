package com.campusdesk.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.campusdesk.testutil.Fixtures;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;

class DashboardStatsTest {

    private static final Instant NOW = Fixtures.T0;

    private static Ticket ticket(String id, TicketStatus status, Instant created) {
        return Fixtures.ticketIn(id, status, Fixtures.REQ1, Fixtures.AGT1, created);
    }

    private static Ticket withPriority(String id, Priority priority) {
        Ticket t = ticket(id, TicketStatus.NEW, Fixtures.T0);
        t.setPriority(priority);
        return t;
    }

    private static Ticket resolvedAfter(String id, TicketStatus status, Duration duration) {
        Ticket t = ticket(id, status, Fixtures.T0);
        t.setResolvedAt(Fixtures.T0.plus(duration));
        return t;
    }

    @Test
    void countsTicketsByStatusIncludingZeros() {
        List<Ticket> tickets = List.of(
                ticket("T-0001", TicketStatus.NEW, Fixtures.T0),
                ticket("T-0002", TicketStatus.NEW, Fixtures.T0),
                ticket("T-0003", TicketStatus.IN_PROGRESS, Fixtures.T0));
        Map<TicketStatus, Long> expected = Map.of(
                TicketStatus.NEW, 2L, TicketStatus.ASSIGNED, 0L, TicketStatus.IN_PROGRESS, 1L,
                TicketStatus.WAITING_FOR_REQUESTER, 0L, TicketStatus.RESOLVED, 0L,
                TicketStatus.CLOSED, 0L, TicketStatus.CANCELLED, 0L);
        assertEquals(expected, DashboardStats.of(tickets, NOW).byStatus());
    }

    @Test
    void countsTicketsByPriorityIncludingZeros() {
        List<Ticket> tickets = List.of(
                withPriority("T-0001", Priority.P1),
                withPriority("T-0002", Priority.P3),
                withPriority("T-0003", Priority.P3));
        assertEquals(Map.of(Priority.P1, 1L, Priority.P2, 0L, Priority.P3, 2L, Priority.P4, 0L),
                DashboardStats.of(tickets, NOW).byPriority());
    }

    @Test
    void countsOnlyTicketsOverdueAtTheGivenTime() {
        Instant now = Fixtures.T0.plus(Duration.ofHours(8)).plusSeconds(1);
        List<Ticket> tickets = List.of(
                ticket("T-0001", TicketStatus.ASSIGNED, Fixtures.T0),               // 1 s past its deadline
                ticket("T-0002", TicketStatus.ASSIGNED, Fixtures.T0.plusSeconds(1)), // exactly at its deadline
                ticket("T-0003", TicketStatus.CLOSED, Fixtures.T0));                // no longer open
        assertEquals(1, DashboardStats.of(tickets, now).overdueCount());
    }

    @Test
    void averagesResolutionHoursOfResolvedTicketsOnly() {
        List<Ticket> tickets = List.of(
                resolvedAfter("T-0001", TicketStatus.RESOLVED, Duration.ofMinutes(90)),
                resolvedAfter("T-0002", TicketStatus.CLOSED, Duration.ofHours(4)),
                ticket("T-0003", TicketStatus.IN_PROGRESS, Fixtures.T0));
        assertEquals(OptionalDouble.of(2.75), DashboardStats.of(tickets, NOW).averageResolutionHours());
    }

    @Test
    void averageIsEmptyWhenNothingIsResolved() {
        List<Ticket> tickets = List.of(ticket("T-0001", TicketStatus.NEW, Fixtures.T0));
        assertEquals(OptionalDouble.empty(), DashboardStats.of(tickets, NOW).averageResolutionHours());
    }

    @Test
    void emptyDeskShowsZeroForEveryPriority() {
        assertEquals(Map.of(Priority.P1, 0L, Priority.P2, 0L, Priority.P3, 0L, Priority.P4, 0L),
                DashboardStats.of(List.of(), NOW).byPriority());
    }
}
