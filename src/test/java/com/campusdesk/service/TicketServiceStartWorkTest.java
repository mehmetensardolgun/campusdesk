package com.campusdesk.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.persistence.InMemoryTicketRepository;
import com.campusdesk.testutil.Fixtures;
import com.campusdesk.testutil.MutableClock;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/** C05 / SR-05: only the assigned agent may start work on a ticket. */
class TicketServiceStartWorkTest {

    private InMemoryTicketRepository repo;
    private MutableClock clock;
    private TicketService service;

    @BeforeEach
    void setUp() {
        repo = new InMemoryTicketRepository();
        clock = new MutableClock(Fixtures.T0);
        service = new TicketService(repo, Fixtures.users(), clock);
    }

    private Ticket saved(Ticket ticket) {
        return repo.save(ticket);
    }

    private static void assertCode(ErrorCode expected, Executable action) {
        DeskException e = assertThrows(DeskException.class, action);
        assertEquals(expected, e.getCode());
    }

    private void assertUnchanged(TicketStatus expectedStatus) {
        Ticket after = repo.findById("T-0001").orElseThrow();
        assertEquals(expectedStatus, after.getStatus());
        assertEquals(0, after.getVersion());
        assertEquals(0, after.getEvents().size());
        assertNull(after.getFirstResponseAt());
    }

    @Test
    void otherAgentIsForbidden() {
        Ticket t = saved(Fixtures.ticketIn("T-0001", TicketStatus.ASSIGNED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
        assertCode(ErrorCode.FORBIDDEN, () -> service.startWork(Fixtures.AGT2, "T-0001", t.getVersion()));
        assertUnchanged(TicketStatus.ASSIGNED);
    }

    @Test
    void requesterIsForbidden() {
        Ticket t = saved(Fixtures.ticketIn("T-0001", TicketStatus.ASSIGNED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
        assertCode(ErrorCode.FORBIDDEN, () -> service.startWork(Fixtures.REQ1, "T-0001", t.getVersion()));
        assertUnchanged(TicketStatus.ASSIGNED);
    }

    @Test
    void supervisorIsForbidden() {
        Ticket t = saved(Fixtures.ticketIn("T-0001", TicketStatus.ASSIGNED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
        assertCode(ErrorCode.FORBIDDEN, () -> service.startWork(Fixtures.SUP, "T-0001", t.getVersion()));
        assertUnchanged(TicketStatus.ASSIGNED);
    }

    @Test
    void assigneeStartsWork() {
        saved(Fixtures.ticketIn("T-0001", TicketStatus.ASSIGNED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
        clock.advance(Duration.ofMinutes(30));

        Ticket t = service.startWork(Fixtures.AGT1, "T-0001", 0);

        assertEquals(TicketStatus.IN_PROGRESS, t.getStatus());
        assertEquals(clock.instant(), t.getFirstResponseAt());
        assertEquals(1, t.getVersion());
        assertEquals(1, t.getEvents().size());
        assertEquals(TicketStatus.IN_PROGRESS, repo.findById("T-0001").orElseThrow().getStatus());
    }

    @Test
    void unknownTicketIsNotFound() {
        assertCode(ErrorCode.NOT_FOUND, () -> service.startWork(Fixtures.AGT1, "T-9999", 0));
    }

    @Test
    void permissionIsCheckedBeforeTransition() {
        Ticket t = saved(Fixtures.ticketIn("T-0001", TicketStatus.RESOLVED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
        assertCode(ErrorCode.FORBIDDEN, () -> service.startWork(Fixtures.AGT2, "T-0001", t.getVersion()));
        assertUnchanged(TicketStatus.RESOLVED);
    }

    @Test
    void assigneeCannotStartFromResolved() {
        Ticket t = saved(Fixtures.ticketIn("T-0001", TicketStatus.RESOLVED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
        assertCode(ErrorCode.INVALID_TRANSITION, () -> service.startWork(Fixtures.AGT1, "T-0001", t.getVersion()));
        assertUnchanged(TicketStatus.RESOLVED);
    }
}