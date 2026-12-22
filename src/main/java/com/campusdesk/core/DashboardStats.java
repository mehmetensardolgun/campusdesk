package com.campusdesk.core;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/** SR-14: figures of the service dashboard; the average is empty while no ticket has been resolved. */
public record DashboardStats(Map<TicketStatus, Long> byStatus, Map<Priority, Long> byPriority,
                             long overdueCount, OptionalDouble averageResolutionHours) {

    public static DashboardStats of(List<Ticket> tickets, Instant now) {
        Map<TicketStatus, Long> byStatus = new EnumMap<>(TicketStatus.class);
        for (TicketStatus status : TicketStatus.values()) {
            byStatus.put(status, tickets.stream().filter(t -> t.getStatus() == status).count());
        }
        Map<Priority, Long> byPriority = new EnumMap<>(Priority.class);
        for (Priority priority : Priority.values()) {
            byPriority.put(priority, tickets.stream().filter(t -> t.getPriority() == priority).count());
        }
        long overdue = tickets.stream().filter(t -> OverduePolicy.isOverdue(t, now)).count();
        OptionalDouble average = tickets.stream()
                .filter(t -> t.getResolvedAt() != null)
                .mapToDouble(t -> Duration.between(t.getCreatedAt(), t.getResolvedAt()).toSeconds() / 3600.0)
                .average();
        return new DashboardStats(byStatus, byPriority, overdue, average);
    }
}
