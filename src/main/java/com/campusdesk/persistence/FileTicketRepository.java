package com.campusdesk.persistence;

import com.campusdesk.core.Ticket;
import com.campusdesk.service.TicketRepository;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/** Keeps every ticket in its own file, so that tickets survive a restart. */
public class FileTicketRepository implements TicketRepository {

    // RED stub (C15): nothing is stored yet
    public FileTicketRepository(Path folder) { }

    @Override
    public Ticket save(Ticket ticket) { return ticket.copy(); }

    @Override
    public Optional<Ticket> findById(String id) { return Optional.empty(); }

    @Override
    public List<Ticket> findAll() { return List.of(); }

    @Override
    public long countActiveAssignedTo(String agentId) { return 0; }

    @Override
    public String nextId() { return ""; }
}
