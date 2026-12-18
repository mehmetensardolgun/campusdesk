package com.campusdesk.core;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Ticket aggregate (plain state holder; rules live in policies and services). */
public class Ticket {
    private final String id;
    private final String title;
    private final String description;
    private final Category category;
    private final Level impact;
    private final Level urgency;
    private Priority priority;
    private TicketStatus status = TicketStatus.NEW;
    private final String requesterId;
    private String assigneeId;
    private final Instant createdAt;
    private Instant firstResponseDue;
    private Instant resolutionDue;
    private Instant firstResponseAt;
    private Instant resolvedAt;
    private String resolutionNote;
    private String waitReason;
    private int reopenCount;
    private boolean overdueFlagged;
    private long version;
    private final List<TicketEvent> events = new ArrayList<>();

    public Ticket(String id, String title, String description, Category category, Level impact, Level urgency,
                  Priority priority, String requesterId, Instant createdAt, Instant firstResponseDue,
                  Instant resolutionDue) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.impact = impact;
        this.urgency = urgency;
        this.priority = priority;
        this.requesterId = requesterId;
        this.createdAt = createdAt;
        this.firstResponseDue = firstResponseDue;
        this.resolutionDue = resolutionDue;
    }

    /** Deep copy so that repositories never share mutable state with callers. */
    public Ticket copy() {
        Ticket c = new Ticket(id, title, description, category, impact, urgency, priority, requesterId, createdAt,
                firstResponseDue, resolutionDue);
        c.status = status;
        c.assigneeId = assigneeId;
        c.firstResponseAt = firstResponseAt;
        c.resolvedAt = resolvedAt;
        c.resolutionNote = resolutionNote;
        c.waitReason = waitReason;
        c.reopenCount = reopenCount;
        c.overdueFlagged = overdueFlagged;
        c.version = version;
        c.events.addAll(events);
        return c;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public Level getImpact() { return impact; }
    public Level getUrgency() { return urgency; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public String getRequesterId() { return requesterId; }
    public String getAssigneeId() { return assigneeId; }
    public void setAssigneeId(String assigneeId) { this.assigneeId = assigneeId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getFirstResponseDue() { return firstResponseDue; }
    public void setFirstResponseDue(Instant v) { this.firstResponseDue = v; }
    public Instant getResolutionDue() { return resolutionDue; }
    public void setResolutionDue(Instant v) { this.resolutionDue = v; }
    public Instant getFirstResponseAt() { return firstResponseAt; }
    public void setFirstResponseAt(Instant v) { this.firstResponseAt = v; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant v) { this.resolvedAt = v; }
    public String getResolutionNote() { return resolutionNote; }
    public void setResolutionNote(String v) { this.resolutionNote = v; }
    public String getWaitReason() { return waitReason; }
    public void setWaitReason(String v) { this.waitReason = v; }
    public int getReopenCount() { return reopenCount; }
    public void setReopenCount(int v) { this.reopenCount = v; }
    public boolean isOverdueFlagged() { return overdueFlagged; }
    public void setOverdueFlagged(boolean v) { this.overdueFlagged = v; }
    public long getVersion() { return version; }
    public void setVersion(long v) { this.version = v; }
    public List<TicketEvent> getEvents() { return Collections.unmodifiableList(events); }
    public void addEvent(TicketEvent e) { events.add(e); }
}
