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
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/** C06 / SR-06: only a supervisor assigns, only to an agent with fewer than 5 active tickets. */
class TicketServiceAssignTest {

    private final MutableClock clock = new MutableClock(Fixtures.T0);
    private final InMemoryTicketRepository repo = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(repo, Fixtures.users(), clock);

    private Ticket saved(Ticket ticket) {
        return repo.save(ticket);
    }

    private static void assertCode(ErrorCode expected, Executable action) {
        assertEquals(expected, assertThrows(DeskException.class, action).getCode());
    }

    private void agentHasActive(String agent, int count) {
        for (int i = 1; i <= count; i++) {
            saved(Fixtures.ticketIn("A-" + i, TicketStatus.IN_PROGRESS, Fixtures.REQ2, agent, Fixtures.T0));
        }
    }

    private void newTicket() {
        saved(Fixtures.ticketIn("T-0001", TicketStatus.NEW, Fixtures.REQ1, null, Fixtures.T0));
    }

    private void assertStillNew() {
        Ticket after = repo.findById("T-0001").orElseThrow();
        assertEquals(TicketStatus.NEW, after.getStatus());
        assertNull(after.getAssigneeId());
        assertEquals(0, after.getVersion());
        assertEquals(0, after.getEvents().size());
    }

    @Test
    void fifthTicketIsAccepted() {
        agentHasActive(Fixtures.AGT1, 4);
        newTicket();

        Ticket t = service.assign(Fixtures.SUP, "T-0001", Fixtures.AGT1, 0);

        assertEquals(TicketStatus.ASSIGNED, t.getStatus());
        assertEquals(Fixtures.AGT1, t.getAssigneeId());
        assertEquals(1, t.getVersion());
        assertEquals(1, t.getEvents().size());
        assertEquals(5, repo.countActiveAssignedTo(Fixtures.AGT1));
    }

    @Test
    void sixthTicketIsRejected() {
        agentHasActive(Fixtures.AGT1, 5);
        newTicket();

        assertCode(ErrorCode.WORKLOAD_LIMIT, () -> service.assign(Fixtures.SUP, "T-0001", Fixtures.AGT1, 0));

        assertStillNew();
    }

    @Test
    void nonAgentAssigneeIsRejected() {
        newTicket();

        assertCode(ErrorCode.VALIDATION_ERROR, () -> service.assign(Fixtures.SUP, "T-0001", Fixtures.REQ2, 0));

        assertStillNew();
    }

    @Test
    void requesterCannotAssign() {
        newTicket();

        assertCode(ErrorCode.FORBIDDEN, () -> service.assign(Fixtures.REQ1, "T-0001", Fixtures.AGT1, 0));

        assertStillNew();
    }

    @Test
    void agentCannotAssign() {
        newTicket();

        assertCode(ErrorCode.FORBIDDEN, () -> service.assign(Fixtures.AGT2, "T-0001", Fixtures.AGT1, 0));

        assertStillNew();
    }

    @Test
    void reassignToSameAgentIsNotCountedTwice() {
        agentHasActive(Fixtures.AGT1, 4);
        saved(Fixtures.ticketIn("T-0001", TicketStatus.ASSIGNED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));

        Ticket t = service.assign(Fixtures.SUP, "T-0001", Fixtures.AGT1, 0);

        assertEquals(TicketStatus.ASSIGNED, t.getStatus());
        assertEquals(Fixtures.AGT1, t.getAssigneeId());
        assertEquals(1, t.getVersion());
        assertEquals(1, t.getEvents().size());
        assertEquals(5, repo.countActiveAssignedTo(Fixtures.AGT1));
    }

    @Test
    void ticketInProgressCanBeReassigned() {
        saved(Fixtures.ticketIn("T-0001", TicketStatus.IN_PROGRESS, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));

        Ticket t = service.assign(Fixtures.SUP, "T-0001", Fixtures.AGT2, 0);

        assertEquals(TicketStatus.IN_PROGRESS, t.getStatus());
        assertEquals(Fixtures.AGT2, t.getAssigneeId());
        assertEquals(1, t.getVersion());
        assertEquals(1, t.getEvents().size());
        assertEquals(0, repo.countActiveAssignedTo(Fixtures.AGT1));
        assertEquals(1, repo.countActiveAssignedTo(Fixtures.AGT2));
    }

    @Test
    void ticketsThatAreWaitingOrFinishedCannotBeAssigned() {
        List<TicketStatus> statuses = List.of(TicketStatus.WAITING_FOR_REQUESTER, TicketStatus.RESOLVED,
                TicketStatus.CLOSED, TicketStatus.CANCELLED);
        for (TicketStatus status : statuses) {
            String id = "X-" + status.name();
            saved(Fixtures.ticketIn(id, status, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));

            assertCode(ErrorCode.INVALID_TRANSITION, () -> service.assign(Fixtures.SUP, id, Fixtures.AGT2, 0));

            Ticket after = repo.findById(id).orElseThrow();
            assertEquals(status, after.getStatus());
            assertEquals(Fixtures.AGT1, after.getAssigneeId());
            assertEquals(0, after.getVersion());
            assertEquals(0, after.getEvents().size());
        }
    }

    @Test
    void permissionIsCheckedBeforeTransition() {
        saved(Fixtures.ticketIn("T-0001", TicketStatus.RESOLVED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));

        assertCode(ErrorCode.FORBIDDEN, () -> service.assign(Fixtures.REQ1, "T-0001", Fixtures.AGT2, 0));
    }

    @Test
    void unknownTicketIsNotFound() {
        assertCode(ErrorCode.NOT_FOUND, () -> service.assign(Fixtures.SUP, "T-9999", Fixtures.AGT1, 0));
    }
}