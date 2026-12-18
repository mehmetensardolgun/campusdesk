package com.campusdesk.core;

/** Ticket priority. P1 is the most urgent. */
public enum Priority {
    P1, P2, P3, P4;

    /** Raises the priority by one level; P1 stays P1. */
    public Priority raise() {
        return this == P1 ? P1 : values()[ordinal() - 1];
    }
}
