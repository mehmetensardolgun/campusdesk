package com.campusdesk.core;

public enum TicketStatus {
    NEW, ASSIGNED, IN_PROGRESS, WAITING_FOR_REQUESTER, RESOLVED, CLOSED, CANCELLED;

    /** Counts towards an agent's workload (limit 5). */
    public boolean countsForWorkload() {
        return this == ASSIGNED || this == IN_PROGRESS || this == WAITING_FOR_REQUESTER;
    }

    /** Still subject to SLA deadlines. */
    public boolean isOpenForSla() {
        return this == NEW || countsForWorkload();
    }
}
