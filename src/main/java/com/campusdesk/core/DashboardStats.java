package com.campusdesk.core;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.Function;

/** SR-14: figures of the service dashboard; the average is empty while no ticket has been resolved. */
public record DashboardStats(Map<TicketStatus, Long> byStatus, Map<Priority, Long> byPriority,
                             long overdueCount, OptionalDouble averageResolutionHours) {
    private static final double SECONDS_PER_HOUR = 3600.0;

    public static DashboardStats of(List<Ticket> tickets, Instant now) {
        return new DashboardStats(
                countBy(TicketStatus.class, Ticket::getStatus, tickets),
                countBy(Priority.class, Ticket::getPriority, tickets),
                tickets.stream().filter(t -> OverduePolicy.isOverdue(t, now)).count(),
                averageResolutionHours(tickets));
    }

    /** Counts tickets per enum value; values without tickets are present with 0. */
    private static <E extends Enum<E>> Map<E, Long> countBy(Class<E> type, Function<Ticket, E> key,
                                                            List<Ticket> tickets) {
        Map<E, Long> counts = new EnumMap<>(type);
        for (E value : type.getEnumConstants()) {
            counts.put(value, 0L);
        }
        for (Ticket ticket : tickets) {
            counts.merge(key.apply(ticket), 1L, Long::sum);
        }
        return counts;
    }

    private static OptionalDouble averageResolutionHours(List<Ticket> tickets) {
        return tickets.stream()
                .filter(t -> t.getResolvedAt() != null)
                .mapToDouble(t -> Duration.between(t.getCreatedAt(), t.getResolvedAt()).toSeconds() / SECONDS_PER_HOUR)
                .average();
    }
}
