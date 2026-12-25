package com.campusdesk.service;

import com.campusdesk.core.Category;
import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;
import com.campusdesk.core.Level;
import com.campusdesk.core.Priority;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.persistence.InMemoryTicketRepository;
import com.campusdesk.testutil.Fixtures;
import com.campusdesk.testutil.MutableClock;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketServiceCreateTest {
    private static final Category CATEGORY = Category.values()[0];

    private final MutableClock clock = new MutableClock(Fixtures.T0);
    private final InMemoryTicketRepository repo = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(repo, Fixtures.users(), clock);

    private static NewTicket request(String title, String description, Level impact, Level urgency) {
        return new NewTicket(title, description, CATEGORY, impact, urgency);
    }

    private static NewTicket validRequest() {
        return request("Printer is broken", "The printer on floor two does not print.", Level.HIGH, Level.MEDIUM);
    }

    private void assertRejected(ErrorCode expected, String callerId, NewTicket request) {
        DeskException e = assertThrows(DeskException.class, () -> service.create(callerId, request));
        assertEquals(expected, e.getCode());
        assertEquals(0, repo.findAll().size());
    }

    @Test
    void requesterCreatesTicketInNewStatus() {
        Ticket t = service.create(Fixtures.REQ1, validRequest());
        assertEquals(TicketStatus.NEW, t.getStatus());
        assertEquals(Fixtures.REQ1, t.getRequesterId());
        assertEquals("Printer is broken", t.getTitle());
        assertEquals(1, repo.findAll().size());
    }

    @Test
    void priorityIsDerivedFromImpactAndUrgency() {
        Ticket t = service.create(Fixtures.REQ1, validRequest());
        assertEquals(Priority.P2, t.getPriority());
    }

    @Test
    void deadlinesAreSetFromTheSlaOfThePriority() {
        Ticket t = service.create(Fixtures.REQ1, validRequest());
        assertEquals(Fixtures.T0, t.getCreatedAt());
        assertEquals(Fixtures.T0.plus(Duration.ofHours(4)), t.getFirstResponseDue());
        assertEquals(Fixtures.T0.plus(Duration.ofHours(24)), t.getResolutionDue());
    }

    @Test
    void createdEventIsRecorded() {
        Ticket t = service.create(Fixtures.REQ1, validRequest());
        assertEquals(1, t.getEvents().size());
        assertEquals("CREATED", t.getEvents().get(0).type());
        assertEquals(Fixtures.REQ1, t.getEvents().get(0).actorId());
    }

    @Test
    void agentCannotCreate() {
        assertRejected(ErrorCode.FORBIDDEN, Fixtures.AGT1, validRequest());
    }

    @Test
    void supervisorCannotCreate() {
        assertRejected(ErrorCode.FORBIDDEN, Fixtures.SUP, validRequest());
    }

    @Test
    void permissionIsCheckedBeforeInput() {
        assertRejected(ErrorCode.FORBIDDEN, Fixtures.AGT1,
                request("ab", "short", Level.HIGH, Level.HIGH));
    }

    @Test
    void shortTitleIsRejectedAndNothingIsSaved() {
        assertRejected(ErrorCode.VALIDATION_ERROR, Fixtures.REQ1,
                request("ab", "The printer on floor two does not print.", Level.HIGH, Level.HIGH));
    }

    @Test
    void shortDescriptionIsRejectedAndNothingIsSaved() {
        assertRejected(ErrorCode.VALIDATION_ERROR, Fixtures.REQ1,
                request("Printer is broken", "too short", Level.HIGH, Level.HIGH));
    }

    @Test
    void titleIsTrimmedBeforeStoring() {
        Ticket t = service.create(Fixtures.REQ1,
                request("   Printer   ", "The printer on floor two does not print.", Level.HIGH, Level.HIGH));
        assertEquals("Printer", t.getTitle());
    }
}