package com.campusdesk.service;

import com.campusdesk.core.Ticket;
import java.time.Clock;

/** Application service. First version: C05 (SR-05). */
public class TicketService {

    private final TicketRepository repo;
    private final UserDirectory users;
    private final Clock clock;

    public TicketService(TicketRepository repo, UserDirectory users, Clock clock) {
        this.repo = repo;
        this.users = users;
        this.clock = clock;
    }

    public Ticket startWork(String callerId, String ticketId, long expectedVersion) {
        return repo.findById(ticketId).orElse(null);
    }
}