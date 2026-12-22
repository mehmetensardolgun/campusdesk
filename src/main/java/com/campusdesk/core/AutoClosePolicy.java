package com.campusdesk.core;

import java.time.Instant;

/** SR-10: closes a RESOLVED ticket automatically when the reopen window of 72 h has passed. */
public final class AutoClosePolicy {
    private AutoClosePolicy() {}

    /** Closes the ticket if it is due and returns whether it was closed. */
    public static boolean closeIfDue(Ticket ticket, Instant now) {
        return false; // RED stub (C13): the rule is not implemented yet
    }
}
