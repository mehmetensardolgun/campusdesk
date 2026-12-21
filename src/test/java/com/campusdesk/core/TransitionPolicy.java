package com.campusdesk.core;

import static com.campusdesk.core.TicketStatus.ASSIGNED;
import static com.campusdesk.core.TicketStatus.CANCELLED;
import static com.campusdesk.core.TicketStatus.CLOSED;
import static com.campusdesk.core.TicketStatus.IN_PROGRESS;
import static com.campusdesk.core.TicketStatus.NEW;
import static com.campusdesk.core.TicketStatus.RESOLVED;
import static com.campusdesk.core.TicketStatus.WAITING_FOR_REQUESTER;

public final class TransitionPolicy {
    private TransitionPolicy() {}

    public static void require(TicketStatus from, TicketStatus to) {
        if (!isAllowed(from, to)) {
            throw new DeskException(ErrorCode.INVALID_TRANSITION,
                    "cannot move a ticket from " + from + " to " + to);
        }
    }

    public static boolean isAllowed(TicketStatus from, TicketStatus to) {
        return switch (from) {
            case NEW -> to == ASSIGNED || to == CANCELLED;
            case ASSIGNED -> to == IN_PROGRESS || to == CANCELLED;
            case IN_PROGRESS -> to == WAITING_FOR_REQUESTER || to == RESOLVED;
            case WAITING_FOR_REQUESTER -> to == IN_PROGRESS;
            case RESOLVED -> to == CLOSED || to == IN_PROGRESS;
            case CLOSED, CANCELLED -> false;
        };
    }
}