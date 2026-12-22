package com.campusdesk.core;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/** SR-14: figures of the service dashboard; the average is empty while no ticket has been resolved. */
public record DashboardStats(Map<TicketStatus, Long> byStatus, Map<Priority, Long> byPriority,
                             long overdueCount, OptionalDouble averageResolutionHours) {

    public static DashboardStats of(List<Ticket> tickets, Instant now) {
        // RED stub (C12): nothing is calculated yet
        return new DashboardStats(Map.of(), Map.of(), 0, OptionalDouble.empty());
    }
}
