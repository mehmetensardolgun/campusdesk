package com.campusdesk.service;

import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.persistence.InMemoryTicketRepository;
import com.campusdesk.testutil.Fixtures;
import com.campusdesk.testutil.MutableClock;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketServiceReadTest {
    private final MutableClock clock = new MutableClock(Fixtures.T0);
    private final InMemoryTicketRepository repo = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(repo, Fixtures.users(), clock);

    private void add(String id, String requesterId) {
        repo.save(Fixtures.ticketIn(id, TicketStatus.ASSIGNED, requesterId, Fixtures.AGT1, Fixtures.T0));
    }

    private void addThree() {
        add("T-1", Fixtures.REQ1);
        add("T-2", Fixtures.REQ2);
        add("T-3", Fixtures.REQ1);
    }

    private List<String> listedIds(String callerId) {
        return service.list(callerId).stream().map(Ticket::getId).sorted().toList();
    }

    private void assertCode(ErrorCode expected, Runnable call) {
        assertEquals(expected, assertThrows(DeskException.class, call::run).getCode());
    }

    @Test
    void requesterSeesTheirOwnTicket() {
        add("T-1", Fixtures.REQ1);
        assertEquals("T-1", service.get(Fixtures.REQ1, "T-1").getId());
    }

    @Test
    void requesterCannotSeeAnotherRequestersTicket() {
        add("T-1", Fixtures.REQ1);
        assertCode(ErrorCode.FORBIDDEN, () -> service.get(Fixtures.REQ2, "T-1"));
    }

    @Test
    void agentSeesAnyTicket() {
        add("T-1", Fixtures.REQ1);
        assertEquals("T-1", service.get(Fixtures.AGT2, "T-1").getId());
    }

    @Test
    void supervisorSeesAnyTicket() {
        add("T-1", Fixtures.REQ1);
        assertEquals("T-1", service.get(Fixtures.SUP, "T-1").getId());
    }

    @Test
    void unknownTicketIsNotFound() {
        assertCode(ErrorCode.NOT_FOUND, () -> service.get(Fixtures.REQ1, "T-404"));
    }

    @Test
    void unknownCallerIsForbidden() {
        add("T-1", Fixtures.REQ1);
        assertCode(ErrorCode.FORBIDDEN, () -> service.get("u-nobody", "T-1"));
    }

    @Test
    void requesterListsOnlyTheirOwnTickets() {
        addThree();
        assertEquals(List.of("T-1", "T-3"), listedIds(Fixtures.REQ1));
    }

    @Test
    void agentListsAllTickets() {
        addThree();
        assertEquals(List.of("T-1", "T-2", "T-3"), listedIds(Fixtures.AGT2));
    }

    @Test
    void supervisorListsAllTickets() {
        addThree();
        assertEquals(List.of("T-1", "T-2", "T-3"), listedIds(Fixtures.SUP));
    }

    @Test
    void unknownCallerCannotList() {
        addThree();
        assertCode(ErrorCode.FORBIDDEN, () -> service.list("u-nobody"));
    }
}