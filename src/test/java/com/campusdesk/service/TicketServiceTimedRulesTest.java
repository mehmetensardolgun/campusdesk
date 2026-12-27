package com.campusdesk.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.campusdesk.core.Category;
import com.campusdesk.core.Level;
import com.campusdesk.core.Priority;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.persistence.InMemoryTicketRepository;
import com.campusdesk.testutil.Fixtures;
import com.campusdesk.testutil.MutableClock;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class TicketServiceTimedRulesTest {
    private static final Instant FIRST_DUE = Fixtures.T0.plus(Duration.ofHours(8));
    private static final Instant RESOLUTION_DUE = Fixtures.T0.plus(Duration.ofHours(72));
    private static final Duration FIRST_STEP = Duration.ofHours(12).plusSeconds(1);
    private static final Duration AFTER_72H = Duration.ofHours(72).plusSeconds(1);

    private final MutableClock clock = new MutableClock(Fixtures.T0);
    private final InMemoryTicketRepository repo = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(repo, Fixtures.users(), clock);

    private Ticket add(String id, Priority priority, TicketStatus status) {
        Ticket t = new Ticket(id, "Printer is broken", "The printer does not print.",
                Category.values()[0], Level.HIGH, Level.HIGH, priority, Fixtures.REQ1,
                Fixtures.T0, FIRST_DUE, RESOLUTION_DUE);
        t.setStatus(status);
        if (status == TicketStatus.RESOLVED) {
            t.setResolvedAt(Fixtures.T0);
        }
        if (status == TicketStatus.IN_PROGRESS) {
            t.setFirstResponseAt(Fixtures.T0.plusSeconds(60));
        }
        repo.save(t);
        return t;
    }

    private Ticket stored(String id) {
        return repo.findById(id).orElseThrow();
    }

    @Test
    void waitingTicketIsEscalatedAndSaved() {
        add("T-1", Priority.P3, TicketStatus.NEW);
        clock.advance(FIRST_STEP);
        assertEquals(1, service.runTimedRules());
        assertEquals(Priority.P2, stored("T-1").getPriority());
    }

    @Test
    void resolvedTicketIsClosedAfter72Hours() {
        add("T-1", Priority.P3, TicketStatus.RESOLVED);
        clock.advance(AFTER_72H);
        assertEquals(1, service.runTimedRules());
        assertEquals(TicketStatus.CLOSED, stored("T-1").getStatus());
    }

    @Test
    void resolvedTicketStaysResolvedAtExactly72Hours() {
        add("T-1", Priority.P3, TicketStatus.RESOLVED);
        clock.advance(Duration.ofHours(72));
        assertEquals(0, service.runTimedRules());
        assertEquals(TicketStatus.RESOLVED, stored("T-1").getStatus());
    }

    @Test
    void nothingDueChangesNothing() {
        Ticket t = add("T-1", Priority.P3, TicketStatus.NEW);
        long version = t.getVersion();
        assertEquals(0, service.runTimedRules());
        assertEquals(version, stored("T-1").getVersion());
        assertEquals(Priority.P3, stored("T-1").getPriority());
    }

    @Test
    void returnsTheNumberOfChangedTickets() {
        add("T-1", Priority.P3, TicketStatus.NEW);
        add("T-2", Priority.P4, TicketStatus.ASSIGNED);
        add("T-3", Priority.P3, TicketStatus.IN_PROGRESS);
        clock.advance(FIRST_STEP);
        assertEquals(2, service.runTimedRules());
        assertEquals(Priority.P3, stored("T-3").getPriority());
    }

    @Test
    void secondRunAtTheSameTimeChangesNothing() {
        add("T-1", Priority.P3, TicketStatus.NEW);
        clock.advance(FIRST_STEP);
        assertEquals(1, service.runTimedRules());
        assertEquals(0, service.runTimedRules());
        assertEquals(Priority.P2, stored("T-1").getPriority());
    }

    @Test
    void escalationAndAutoCloseHappenInTheSameRun() {
        add("T-1", Priority.P3, TicketStatus.NEW);
        add("T-2", Priority.P3, TicketStatus.RESOLVED);
        clock.advance(AFTER_72H);
        assertEquals(2, service.runTimedRules());
        assertEquals(Priority.P1, stored("T-1").getPriority());
        assertEquals(TicketStatus.CLOSED, stored("T-2").getStatus());
    }
}