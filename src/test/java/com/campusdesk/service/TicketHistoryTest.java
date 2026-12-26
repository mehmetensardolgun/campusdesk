package com.campusdesk.service;

import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketEvent;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.persistence.InMemoryTicketRepository;
import com.campusdesk.testutil.Fixtures;
import com.campusdesk.testutil.MutableClock;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** SR-13 (CD-17): the history of a ticket over several steps. */
class TicketHistoryTest {
    private static final String NOTE = "Removed the stuck paper.";
    private static final Instant ASSIGNED_AT = Fixtures.T0.plus(Duration.ofHours(1));
    private static final Instant STARTED_AT = Fixtures.T0.plus(Duration.ofHours(2));
    private static final Instant RESOLVED_AT = Fixtures.T0.plus(Duration.ofHours(3));

    private final MutableClock clock = new MutableClock(Fixtures.T0);
    private final InMemoryTicketRepository repo = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(repo, Fixtures.users(), clock);

    private String createdAndAssigned() {
        String id = service.create(Fixtures.REQ1, Fixtures.anyTicket()).getId();
        clock.set(ASSIGNED_AT);
        service.assign(Fixtures.SUP, id, Fixtures.AGT1, 0);
        return id;
    }

    private Ticket stored(String id) {
        return repo.findById(id).orElseThrow();
    }

    @Test
    void historyTellsWhoDidWhatAndWhen() {
        String id = createdAndAssigned();
        clock.set(STARTED_AT);
        service.startWork(Fixtures.AGT1, id, 1);
        clock.set(RESOLVED_AT);
        service.resolve(Fixtures.AGT1, id, NOTE, 2);

        assertEquals(List.of(
                new TicketEvent("CREATED", Fixtures.T0, Fixtures.REQ1, null, TicketStatus.NEW, null),
                new TicketEvent("STATUS_CHANGE", ASSIGNED_AT, Fixtures.SUP,
                        TicketStatus.NEW, TicketStatus.ASSIGNED, "assigned to " + Fixtures.AGT1),
                new TicketEvent("STATUS_CHANGE", STARTED_AT, Fixtures.AGT1,
                        TicketStatus.ASSIGNED, TicketStatus.IN_PROGRESS, null),
                new TicketEvent("STATUS_CHANGE", RESOLVED_AT, Fixtures.AGT1,
                        TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, NOTE)),
                stored(id).getEvents());
        assertEquals(3, stored(id).getVersion());
    }

    @Test
    void rejectedAttemptLeavesNoTrace() {
        String id = createdAndAssigned();
        List<TicketEvent> before = stored(id).getEvents();

        DeskException e = assertThrows(DeskException.class, () -> service.startWork(Fixtures.AGT2, id, 1));

        assertEquals(ErrorCode.FORBIDDEN, e.getCode());
        assertEquals(before, stored(id).getEvents());
        assertEquals(1, stored(id).getVersion());
    }
}
