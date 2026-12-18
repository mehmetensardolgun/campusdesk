package com.campusdesk.core;

import java.time.Instant;

/** Audit trail entry (SR-13). type is e.g. CREATED, STATUS_CHANGE, REASSIGNED, OVERDUE_FLAGGED, ESCALATED. */
public record TicketEvent(String type, Instant at, String actorId, TicketStatus from, TicketStatus to, String note) { }
