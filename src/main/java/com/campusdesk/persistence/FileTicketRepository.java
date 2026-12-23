package com.campusdesk.persistence;

import com.campusdesk.core.Category;
import com.campusdesk.core.Level;
import com.campusdesk.core.Priority;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketEvent;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.service.TicketRepository;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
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
                toProperties(ticket).store(out, null);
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
        return toTicket(p);
    }

    private static Properties toProperties(Ticket t) {
        Properties p = new Properties();
        put(p, "id", t.getId());
        put(p, "title", t.getTitle());
        put(p, "description", t.getDescription());
        put(p, "category", t.getCategory());
        put(p, "impact", t.getImpact());
        put(p, "urgency", t.getUrgency());
        put(p, "priority", t.getPriority());
        put(p, "status", t.getStatus());
        put(p, "requesterId", t.getRequesterId());
        put(p, "assigneeId", t.getAssigneeId());
        put(p, "createdAt", t.getCreatedAt());
        put(p, "firstResponseDue", t.getFirstResponseDue());
        put(p, "resolutionDue", t.getResolutionDue());
        put(p, "firstResponseAt", t.getFirstResponseAt());
        put(p, "resolvedAt", t.getResolvedAt());
        put(p, "resolutionNote", t.getResolutionNote());
        put(p, "waitReason", t.getWaitReason());
        put(p, "reopenCount", t.getReopenCount());
        put(p, "overdueFlagged", t.isOverdueFlagged());
        put(p, "version", t.getVersion());
        put(p, "events", t.getEvents().size());
        for (int i = 0; i < t.getEvents().size(); i++) {
            TicketEvent e = t.getEvents().get(i);
            String prefix = "event." + i + ".";
            put(p, prefix + "type", e.type());
            put(p, prefix + "at", e.at());
            put(p, prefix + "actorId", e.actorId());
            put(p, prefix + "from", e.from());
            put(p, prefix + "to", e.to());
            put(p, prefix + "note", e.note());
        }
        return p;
    }

    private static Ticket toTicket(Properties p) {
        Ticket t = new Ticket(p.getProperty("id"), p.getProperty("title"), p.getProperty("description"),
                constant(Category.class, p.getProperty("category")), constant(Level.class, p.getProperty("impact")),
                constant(Level.class, p.getProperty("urgency")), constant(Priority.class, p.getProperty("priority")),
                p.getProperty("requesterId"), instant(p.getProperty("createdAt")),
                instant(p.getProperty("firstResponseDue")), instant(p.getProperty("resolutionDue")));
        t.setStatus(constant(TicketStatus.class, p.getProperty("status")));
        t.setAssigneeId(p.getProperty("assigneeId"));
        t.setFirstResponseAt(instant(p.getProperty("firstResponseAt")));
        t.setResolvedAt(instant(p.getProperty("resolvedAt")));
        t.setResolutionNote(p.getProperty("resolutionNote"));
        t.setWaitReason(p.getProperty("waitReason"));
        t.setReopenCount(Integer.parseInt(p.getProperty("reopenCount")));
        t.setOverdueFlagged(Boolean.parseBoolean(p.getProperty("overdueFlagged")));
        t.setVersion(Long.parseLong(p.getProperty("version")));
        for (int i = 0; i < Integer.parseInt(p.getProperty("events")); i++) {
            String prefix = "event." + i + ".";
            t.addEvent(new TicketEvent(p.getProperty(prefix + "type"), instant(p.getProperty(prefix + "at")),
                    p.getProperty(prefix + "actorId"), constant(TicketStatus.class, p.getProperty(prefix + "from")),
                    constant(TicketStatus.class, p.getProperty(prefix + "to")), p.getProperty(prefix + "note")));
        }
        return t;
    }

    /** A missing key stands for null. */
    private static void put(Properties p, String key, Object value) {
        if (value != null) {
            p.setProperty(key, value.toString());
        }
    }

    private static Instant instant(String value) {
        return value == null ? null : Instant.parse(value);
    }

    private static <E extends Enum<E>> E constant(Class<E> type, String name) {
        return name == null ? null : Enum.valueOf(type, name);
    }
}
