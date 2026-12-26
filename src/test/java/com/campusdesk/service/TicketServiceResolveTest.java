package com.campusdesk.service;

import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.persistence.InMemoryTicketRepository;
import com.campusdesk.testutil.Fixtures;
import com.campusdesk.testutil.MutableClock;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketServiceResolveTest {
    private static final String ID = "T-1";
    private static final String NOTE = "Replaced the toner cartridge.";

    private final MutableClock clock = new MutableClock(Fixtures.T0);
    private final InMemoryTicketRepository repo = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(repo, Fixtures.users(), clock);

    private void ticketIn(TicketStatus status) {
        repo.save(Fixtures.ticketIn(ID, status, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
    }

    private void assertRejected(ErrorCode expected, String callerId, String note) {
        DeskException e = assertThrows(DeskException.class, () -> service.resolve(callerId, ID, note, 0));
        assertEquals(expected, e.getCode());
        assertEquals(TicketStatus.IN_PROGRESS, repo.findById(ID).orElseThrow().getStatus());
    }

    @Test
    void assignedAgentResolvesAnInProgressTicket() {
        ticketIn(TicketStatus.IN_PROGRESS);
        clock.advance(Duration.ofHours(2));
        Ticket t = service.resolve(Fixtures.AGT1, ID, NOTE, 0);
        assertEquals(TicketStatus.RESOLVED, t.getStatus());
        assertEquals(Fixtures.T0.plus(Duration.ofHours(2)), t.getResolvedAt());
        assertEquals(NOTE, t.getResolutionNote());
    }

    @Test
    void resolvingAddsAnEventToTheHistory() {
        ticketIn(TicketStatus.IN_PROGRESS);
        int before = repo.findById(ID).orElseThrow().getEvents().size();
        Ticket t = service.resolve(Fixtures.AGT1, ID, NOTE, 0);
        assertEquals(before + 1, t.getEvents().size());
        assertEquals(TicketStatus.RESOLVED, t.getEvents().get(t.getEvents().size() - 1).to());
    }

    @Test
    void noteOfNineCharactersIsRejected() {
        ticketIn(TicketStatus.IN_PROGRESS);
        assertRejected(ErrorCode.VALIDATION_ERROR, Fixtures.AGT1, "123456789");
    }

    @Test
    void noteOfTenCharactersIsAccepted() {
        ticketIn(TicketStatus.IN_PROGRESS);
        assertEquals(TicketStatus.RESOLVED, service.resolve(Fixtures.AGT1, ID, "1234567890", 0).getStatus());
    }

    @Test
    void spacesAroundTheNoteAreNotCounted() {
        ticketIn(TicketStatus.IN_PROGRESS);
        assertRejected(ErrorCode.VALIDATION_ERROR, Fixtures.AGT1, "   123456789   ");
    }

    @Test
    void theNoteIsStoredTrimmed() {
        ticketIn(TicketStatus.IN_PROGRESS);
        assertEquals("1234567890", service.resolve(Fixtures.AGT1, ID, "  1234567890  ", 0).getResolutionNote());
    }

    @Test
    void anotherAgentIsForbidden() {
        ticketIn(TicketStatus.IN_PROGRESS);
        assertRejected(ErrorCode.FORBIDDEN, Fixtures.AGT2, NOTE);
    }

    @Test
    void permissionIsCheckedBeforeTheNote() {
        ticketIn(TicketStatus.IN_PROGRESS);
        assertRejected(ErrorCode.FORBIDDEN, Fixtures.AGT2, "short");
    }

    @Test
    void onlyAnInProgressTicketCanBeResolved() {
        ticketIn(TicketStatus.ASSIGNED);
        DeskException e = assertThrows(DeskException.class, () -> service.resolve(Fixtures.AGT1, ID, NOTE, 0));
        assertEquals(ErrorCode.INVALID_TRANSITION, e.getCode());
        assertEquals(TicketStatus.ASSIGNED, repo.findById(ID).orElseThrow().getStatus());
    }

    @Test
    void unknownTicketIsNotFound() {
        DeskException e = assertThrows(DeskException.class, () -> service.resolve(Fixtures.AGT1, "T-404", NOTE, 0));
        assertEquals(ErrorCode.NOT_FOUND, e.getCode());
    }
}