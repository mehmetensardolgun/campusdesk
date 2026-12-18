package com.campusdesk.persistence;

import com.campusdesk.core.Ticket;
import com.campusdesk.service.TicketRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryTicketRepository implements TicketRepository {
    private final Map<String, Ticket> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Ticket save(Ticket ticket) {
        store.put(ticket.getId(), ticket.copy());
        return ticket.copy();
    }

    @Override
    public Optional<Ticket> findById(String id) {
        Ticket t = store.get(id);
        return t == null ? Optional.empty() : Optional.of(t.copy());
    }

    @Override
    public List<Ticket> findAll() {
        List<Ticket> all = new ArrayList<>();
        for (Ticket t : store.values()) all.add(t.copy());
        all.sort(java.util.Comparator.comparing(Ticket::getId));
        return all;
    }

    @Override
    public long countActiveAssignedTo(String agentId) {
        return store.values().stream()
                .filter(t -> agentId.equals(t.getAssigneeId()) && t.getStatus().countsForWorkload())
                .count();
    }

    @Override
    public String nextId() { return String.format("T-%04d", sequence.incrementAndGet()); }
}
