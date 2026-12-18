package com.campusdesk.service;

import com.campusdesk.core.Ticket;
import java.util.List;
import java.util.Optional;

/** Port. Implementations store and return COPIES of tickets. */
public interface TicketRepository {
    Ticket save(Ticket ticket);

    Optional<Ticket> findById(String id);

    List<Ticket> findAll();

    /** Tickets assigned to the agent in ASSIGNED, IN_PROGRESS or WAITING_FOR_REQUESTER. */
    long countActiveAssignedTo(String agentId);

    String nextId();
}
