package com.campusdesk.core;

import java.time.Duration;
import java.time.Instant;

/** SR-09: a resolved ticket can be reopened up to and including 72 h after the resolution, and at most twice. */
public final class ReopenPolicy {
    private static final Duration WINDOW = Duration.ofHours(72);
    private static final int MAX_REOPENINGS = 2;

    private ReopenPolicy() {}

    /** Throws REOPEN_NOT_ALLOWED if it is too late or the ticket was already reopened twice. */
    public static void require(Ticket ticket, Instant now) {
        if (now.isAfter(ticket.getResolvedAt().plus(WINDOW))) {
            throw new DeskException(ErrorCode.REOPEN_NOT_ALLOWED,
                    "a ticket can only be reopened within " + WINDOW.toHours() + " h after its resolution");
        }
        if (ticket.getReopenCount() >= MAX_REOPENINGS) {
            throw new DeskException(ErrorCode.REOPEN_NOT_ALLOWED,
                    "the ticket was already reopened " + MAX_REOPENINGS + " times");
        }
    }
}
