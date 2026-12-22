package com.campusdesk.core;

import static com.campusdesk.core.TicketStatus.ASSIGNED;
import static com.campusdesk.core.TicketStatus.CANCELLED;
import static com.campusdesk.core.TicketStatus.CLOSED;
import static com.campusdesk.core.TicketStatus.IN_PROGRESS;
import static com.campusdesk.core.TicketStatus.NEW;
import static com.campusdesk.core.TicketStatus.RESOLVED;
import static com.campusdesk.core.TicketStatus.WAITING_FOR_REQUESTER;

import java.util.Map;
import java.util.Set;

/** Status transition table of the SRS (state diagram, nine transitions); CLOSED and CANCELLED are terminal. */
public final class TransitionPolicy {
    private static final Map<TicketStatus, Set<TicketStatus>> TABLE = Map.of(
            NEW, Set.of(ASSIGNED, CANCELLED),
            ASSIGNED, Set.of(IN_PROGRESS, CANCELLED),
            IN_PROGRESS, Set.of(WAITING_FOR_REQUESTER, RESOLVED),
            WAITING_FOR_REQUESTER, Set.of(IN_PROGRESS),
            RESOLVED, Set.of(CLOSED, IN_PROGRESS),
            CLOSED, Set.of(),
            CANCELLED, Set.of());

    private TransitionPolicy() {}

    public static void require(TicketStatus from, TicketStatus to) {
        if (!isAllowed(from, to)) {
            throw new DeskException(ErrorCode.INVALID_TRANSITION,
                    "cannot move a ticket from " + from + " to " + to);
        }
    }

    public static boolean isAllowed(TicketStatus from, TicketStatus to) {
        return TABLE.get(from).contains(to);
    }
}