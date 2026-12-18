package com.campusdesk;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.campusdesk.core.Priority;
import com.campusdesk.persistence.InMemoryTicketRepository;
import org.junit.jupiter.api.Test;

/** Smoke test for the skeleton only (build wiring). Business rules are test-driven in cycles C01..C14. */
class SkeletonTest {
    @Test
    void priorityRaiseKeepsP1() {
        assertEquals(Priority.P1, Priority.P1.raise());
        assertEquals(Priority.P2, Priority.P3.raise());
    }

    @Test
    void repositoryGeneratesSequentialIds() {
        InMemoryTicketRepository r = new InMemoryTicketRepository();
        assertEquals("T-0001", r.nextId());
        assertEquals("T-0002", r.nextId());
    }
}
