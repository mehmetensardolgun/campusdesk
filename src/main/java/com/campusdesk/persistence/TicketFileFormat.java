package com.campusdesk.persistence;

import com.campusdesk.core.Category;
import com.campusdesk.core.Level;
import com.campusdesk.core.Priority;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketEvent;
import com.campusdesk.core.TicketStatus;
import java.time.Instant;
import java.util.Properties;

/** Translates a ticket to and from the key-value form in which it is written to its file. */
final class TicketFileFormat {
    private TicketFileFormat() {}

    static Properties toProperties(Ticket t) {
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

    static Ticket toTicket(Properties p) {
        Ticket t = new Ticket(p.getProperty("id"), p.getProperty("title"), p.getProperty("description"),
                constant(Category.class, p.getProperty("category")), constant(Level.class, p.getProperty("impact")),
                constant(Level.class, p.getProperty("urgency")), constant(Priority.class, p.getProperty("priority")),
                p.getProperty("requesterId"), instant(p.getProperty("createdAt")),
                instant(p.getProperty("firstResponseDue")), instant(p.getProperty("resolutionDue")));
        t.setStatus(constant(TicketStatus.class, p.getProperty("status", "NEW")));
        t.setAssigneeId(p.getProperty("assigneeId"));
        t.setFirstResponseAt(instant(p.getProperty("firstResponseAt")));
        t.setResolvedAt(instant(p.getProperty("resolvedAt")));
        t.setResolutionNote(p.getProperty("resolutionNote"));
        t.setWaitReason(p.getProperty("waitReason"));
        t.setReopenCount(Integer.parseInt(p.getProperty("reopenCount", "0")));
        t.setOverdueFlagged(Boolean.parseBoolean(p.getProperty("overdueFlagged")));
        t.setVersion(Long.parseLong(p.getProperty("version", "0")));
        for (int i = 0; i < Integer.parseInt(p.getProperty("events", "0")); i++) {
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
