package com.campusdesk.persistence;

import com.campusdesk.core.Ticket;
import com.campusdesk.service.TicketRepository;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.TreeMap;

/** Keeps every ticket in its own file, so that tickets survive a restart. */
public class FileTicketRepository implements TicketRepository {
    private static final String SUFFIX = ".properties";

    private final Path folder;
    private final Map<String, Ticket> tickets = new TreeMap<>();
    private long lastNumber;

    public FileTicketRepository(Path folder) {
        this.folder = folder;
        try {
            Files.createDirectories(folder);
            try (DirectoryStream<Path> files = Files.newDirectoryStream(folder, "*" + SUFFIX)) {
                for (Path file : files) {
                    Ticket ticket = read(file);
                    tickets.put(ticket.getId(), ticket);
                    if (ticket.getId().matches("T-\\d+")) {
                        lastNumber = Math.max(lastNumber, Long.parseLong(ticket.getId().substring(2)));
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("cannot load tickets from " + folder, e);
        }
    }

    /** Writes the file first: if that fails, the stored ticket stays unchanged. */
    @Override
    public synchronized Ticket save(Ticket ticket) {
        Path file = folder.resolve(ticket.getId() + SUFFIX);
        Path temporary = folder.resolve(ticket.getId() + ".tmp");
        try {
            try (Writer out = Files.newBufferedWriter(temporary)) {
                TicketFileFormat.toProperties(ticket).store(out, null);
            }
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot save ticket " + ticket.getId(), e);
        }
        tickets.put(ticket.getId(), ticket.copy());
        return ticket.copy();
    }

    @Override
    public synchronized Optional<Ticket> findById(String id) {
        return Optional.ofNullable(tickets.get(id)).map(Ticket::copy);
    }

    @Override
    public synchronized List<Ticket> findAll() {
        return tickets.values().stream().map(Ticket::copy).toList();
    }

    @Override
    public synchronized long countActiveAssignedTo(String agentId) {
        return tickets.values().stream()
                .filter(t -> agentId.equals(t.getAssigneeId()) && t.getStatus().countsForWorkload())
                .count();
    }

    @Override
    public synchronized String nextId() {
        return String.format("T-%04d", ++lastNumber);
    }

    private static Ticket read(Path file) throws IOException {
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(file)) {
            p.load(in);
        }
        return TicketFileFormat.toTicket(p);
    }
}
