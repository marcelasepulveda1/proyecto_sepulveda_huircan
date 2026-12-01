package com.panalsuite.ticketservice.model;

/** Workflow: OPEN -> IN_PROGRESS -> RESOLVED -> CLOSED. */
public enum TicketStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED
}
