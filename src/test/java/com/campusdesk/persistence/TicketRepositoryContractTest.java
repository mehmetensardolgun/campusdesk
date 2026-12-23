package com.campusdesk.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.campusdesk.core.Category;
import com.campusdesk.core.Level;
import com.campusdesk.core.Priority;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketEvent;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.service.TicketRepository;
import com.campusdesk.testutil.Fixtures;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Behaviour that every TicketRepository must show; run once per implementation. */
abstract class TicketRepositoryContractTest {

    protected TicketRepository repo;

    protected abstract TicketRepository createRepository();

    @BeforeEach
    void setUp() {
        repo = createRepository();
    }

    protected static Ticket simpleTicket(String id, TicketStatus status, String assigneeId) {
        return Fixtures.ticketIn(id, status, Fixtures.REQ1, assigneeId, Fixtures.T0);
    }

    /** Every field has its own value, so a lost or swapped field is noticed. */
    protected static Ticket fullTicket(String id) {
        Ticket t = new Ticket(id, "Yazıcı çalışmıyor = # acil", "First line\nsecond line: ğüşöçİ", Category.HARDWARE,
                Level.HIGH, Level.LOW, Priority.P2, Fixtures.REQ1, Fixtures.T0,
                Fixtures.T0.plus(Duration.ofHours(1)), Fixtures.T0.plus(Duration.ofHours(2)));
        t.setStatus(TicketStatus.RESOLVED);
        t.setAssigneeId(Fixtures.AGT1);
        t.setFirstResponseAt(Fixtures.T0.plus(Duration.ofMinutes(3)));
        t.setResolvedAt(Fixtures.T0.plusNanos(4_000_005));
        t.setResolutionNote("  Paper jam removed  ");
        t.setWaitReason("");
        t.setReopenCount(1);
        t.setOverdueFlagged(true);
        t.setVersion(6);
        t.addEvent(new TicketEvent("CREATED", Fixtures.T0, Fixtures.REQ1, null, TicketStatus.NEW, null));
        t.addEvent(new TicketEvent("STATUS_CHANGE", Fixtures.T0.plusSeconds(7), Fixtures.AGT1,
                TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, "note\twith tab"));
        return t;
    }

    protected static void assertSameTicket(Ticket expected, Optional<Ticket> found) {
        Ticket actual = found.orElse(null);
        assertNotNull(actual, "ticket not found");
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getTitle(), actual.getTitle());
        assertEquals(expected.getDescription(), actual.getDescription());
        assertEquals(expected.getCategory(), actual.getCategory());
        assertEquals(expected.getImpact(), actual.getImpact());
        assertEquals(expected.getUrgency(), actual.getUrgency());
        assertEquals(expected.getPriority(), actual.getPriority());
        assertEquals(expected.getStatus(), actual.getStatus());
        assertEquals(expected.getRequesterId(), actual.getRequesterId());
        assertEquals(expected.getAssigneeId(), actual.getAssigneeId());
        assertEquals(expected.getCreatedAt(), actual.getCreatedAt());
        assertEquals(expected.getFirstResponseDue(), actual.getFirstResponseDue());
        assertEquals(expected.getResolutionDue(), actual.getResolutionDue());
        assertEquals(expected.getFirstResponseAt(), actual.getFirstResponseAt());
        assertEquals(expected.getResolvedAt(), actual.getResolvedAt());
        assertEquals(expected.getResolutionNote(), actual.getResolutionNote());
        assertEquals(expected.getWaitReason(), actual.getWaitReason());
        assertEquals(expected.getReopenCount(), actual.getReopenCount());
        assertEquals(expected.isOverdueFlagged(), actual.isOverdueFlagged());
        assertEquals(expected.getVersion(), actual.getVersion());
        assertEquals(expected.getEvents(), actual.getEvents());
    }

    @Test
    void savedTicketIsFoundWithAllFields() {
        repo.save(fullTicket("T-0001"));
        assertSameTicket(fullTicket("T-0001"), repo.findById("T-0001"));
    }

    @Test
    void unknownIdIsNotFound() {
        assertEquals(Optional.empty(), repo.findById("T-9999"));
    }

    @Test
    void savingAgainReplacesTheTicket() {
        repo.save(simpleTicket("T-0001", TicketStatus.NEW, null));
        repo.save(simpleTicket("T-0001", TicketStatus.ASSIGNED, Fixtures.AGT1));
        assertSameTicket(simpleTicket("T-0001", TicketStatus.ASSIGNED, Fixtures.AGT1), repo.findById("T-0001"));
        assertEquals(1, repo.findAll().size());
    }

    @Test
    void changingATicketWithoutSavingDoesNotChangeTheStore() {
        Ticket original = simpleTicket("T-0001", TicketStatus.NEW, null);
        Ticket returned = repo.save(original);
        original.setStatus(TicketStatus.CANCELLED);
        returned.setStatus(TicketStatus.CANCELLED);
        repo.findById("T-0001").ifPresent(t -> t.setStatus(TicketStatus.CANCELLED));
        repo.findAll().forEach(t -> t.setStatus(TicketStatus.CANCELLED));
        assertSameTicket(simpleTicket("T-0001", TicketStatus.NEW, null), repo.findById("T-0001"));
    }

    @Test
    void findAllReturnsTicketsOrderedById() {
        repo.save(simpleTicket("T-0002", TicketStatus.NEW, null));
        repo.save(simpleTicket("T-0003", TicketStatus.NEW, null));
        repo.save(simpleTicket("T-0001", TicketStatus.NEW, null));
        assertEquals(List.of("T-0001", "T-0002", "T-0003"), repo.findAll().stream().map(Ticket::getId).toList());
    }

    @Test
    void countsOnlyActiveTicketsOfTheAgent() {
        int number = 1;
        for (TicketStatus status : TicketStatus.values()) {
            repo.save(simpleTicket("T-000" + number++, status, Fixtures.AGT1));
        }
        repo.save(simpleTicket("T-0008", TicketStatus.ASSIGNED, Fixtures.AGT2));
        repo.save(simpleTicket("T-0009", TicketStatus.NEW, null));
        assertEquals(3, repo.countActiveAssignedTo(Fixtures.AGT1));
    }

    @Test
    void idsAreSequential() {
        assertEquals("T-0001", repo.nextId());
        assertEquals("T-0002", repo.nextId());
    }
}
