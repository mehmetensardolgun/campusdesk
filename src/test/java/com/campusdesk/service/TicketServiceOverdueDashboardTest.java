package com.campusdesk.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.campusdesk.core.Category;
import com.campusdesk.core.DashboardStats;
import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;
import com.campusdesk.core.Level;
import com.campusdesk.core.Priority;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketEvent;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.persistence.InMemoryTicketRepository;
import com.campusdesk.testutil.Fixtures;
import com.campusdesk.testutil.MutableClock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class TicketServiceOverdueDashboardTest {
    private static final Instant FIRST_DUE = Fixtures.T0.plus(Duration.ofHours(8));
    private static final Instant RESOLUTION_DUE = Fixtures.T0.plus(Duration.ofHours(72));
    private static final Duration OVERDUE = Duration.ofHours(8).plusSeconds(1);
    private static final Duration ESCALATION = Duration.ofHours(12).plusSeconds(1);

    private final MutableClock clock = new MutableClock(Fixtures.T0);
    private final InMemoryTicketRepository repo = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(repo, Fixtures.users(), clock);

    private Ticket add(String id, String requester, Priority priority, TicketStatus status) {
        Ticket t = new Ticket(id, "Printer is broken", "The printer does not print.",
                Category.values()[0], Level.HIGH, Level.HIGH, priority, requester,
                Fixtures.T0, FIRST_DUE, RESOLUTION_DUE);
        t.setStatus(status);
        repo.save(t);
        return t;
    }

    private Ticket stored(String id) {
        return repo.findById(id).orElseThrow();
    }

    private void assertCode(ErrorCode expected, Runnable call) {
        assertEquals(expected, assertThrows(DeskException.class, call::run).getCode());
    }

    @Test
    void overdueTicketIsFlaggedOnceWithAnEvent() {
        Ticket t = add("T-1", Fixtures.REQ1, Priority.P3, TicketStatus.NEW);
        long version = t.getVersion();
        clock.advance(OVERDUE);
        assertEquals(1, service.runTimedRules());
        Ticket saved = stored("T-1");
        assertTrue(saved.isOverdueFlagged());
        assertEquals(version + 1, saved.getVersion());
        assertEquals(Priority.P3, saved.getPriority());
        TicketEvent e = saved.getEvents().get(saved.getEvents().size() - 1);
        assertEquals("OVERDUE_FLAGGED", e.type());
        assertEquals("SYSTEM", e.actorId());
        assertEquals(TicketStatus.NEW, e.from());
        assertEquals(TicketStatus.NEW, e.to());
    }

    @Test
    void secondRunDoesNotFlagAgain() {
        add("T-1", Fixtures.REQ1, Priority.P3, TicketStatus.NEW);
        clock.advance(OVERDUE);
        assertEquals(1, service.runTimedRules());
        assertEquals(0, service.runTimedRules());
        assertEquals(1, stored("T-1").getEvents().size());
    }

    @Test
    void ticketIsNotFlaggedExactlyAtTheDeadline() {
        add("T-1", Fixtures.REQ1, Priority.P3, TicketStatus.NEW);
        clock.advance(Duration.ofHours(8));
        assertEquals(0, service.runTimedRules());
        assertFalse(stored("T-1").isOverdueFlagged());
    }

    @Test
    void flagComesBeforeEscalation() {
        Ticket t = add("T-1", Fixtures.REQ1, Priority.P3, TicketStatus.NEW);
        long version = t.getVersion();
        clock.advance(ESCALATION);
        assertEquals(1, service.runTimedRules());
        Ticket saved = stored("T-1");
        List<TicketEvent> events = saved.getEvents();
        assertEquals(2, events.size());
        assertEquals("OVERDUE_FLAGGED", events.get(0).type());
        assertEquals("ESCALATED", events.get(1).type());
        assertEquals(Priority.P2, saved.getPriority());
        assertEquals(version + 2, saved.getVersion());
    }

    @Test
    void alreadyFlaggedTicketIsNotFlaggedAgain() {
        Ticket t = add("T-1", Fixtures.REQ1, Priority.P3, TicketStatus.NEW);
        t.setOverdueFlagged(true);
        repo.save(t);
        clock.advance(OVERDUE);
        assertEquals(0, service.runTimedRules());
        assertEquals(0, stored("T-1").getEvents().size());
    }

    @Test
    void agentSeesTheFiguresOfAllTickets() {
        add("T-1", Fixtures.REQ1, Priority.P3, TicketStatus.NEW);
        add("T-2", Fixtures.REQ2, Priority.P3, TicketStatus.NEW);
        add("T-3", Fixtures.REQ1, Priority.P4, TicketStatus.ASSIGNED);
        DashboardStats stats = service.dashboard(Fixtures.AGT1);
        assertEquals(Long.valueOf(2), stats.byStatus().get(TicketStatus.NEW));
        assertEquals(Long.valueOf(1), stats.byStatus().get(TicketStatus.ASSIGNED));
        assertEquals(Long.valueOf(2), stats.byPriority().get(Priority.P3));
        assertEquals(Long.valueOf(1), stats.byPriority().get(Priority.P4));
    }

    @Test
    void supervisorSeesTheOverdueCount() {
        add("T-1", Fixtures.REQ1, Priority.P3, TicketStatus.NEW);
        clock.advance(OVERDUE);
        assertEquals(1L, service.dashboard(Fixtures.SUP).overdueCount());
    }

    @Test
    void requesterIsForbidden() {
        assertCode(ErrorCode.FORBIDDEN, () -> service.dashboard(Fixtures.REQ1));
    }

    @Test
    void unknownUserIsForbidden() {
        assertCode(ErrorCode.FORBIDDEN, () -> service.dashboard("u-nobody"));
    }
}