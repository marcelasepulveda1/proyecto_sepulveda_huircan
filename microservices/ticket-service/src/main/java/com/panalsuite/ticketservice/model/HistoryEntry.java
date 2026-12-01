package com.panalsuite.ticketservice.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/** One status change. Stored in the "ticket_history" table, linked to its ticket. */
@Embeddable
public class HistoryEntry {

    @Enumerated(EnumType.STRING)
    private TicketStatus fromStatus;

    @Enumerated(EnumType.STRING)
    private TicketStatus toStatus;

    private String changedBy;

    private Long changedAt;

    public HistoryEntry() {
    }

    public HistoryEntry(TicketStatus fromStatus, TicketStatus toStatus, String changedBy, Long changedAt) {
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }

    public TicketStatus getFromStatus() { return fromStatus; }
    public void setFromStatus(TicketStatus fromStatus) { this.fromStatus = fromStatus; }

    public TicketStatus getToStatus() { return toStatus; }
    public void setToStatus(TicketStatus toStatus) { this.toStatus = toStatus; }

    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }

    public Long getChangedAt() { return changedAt; }
    public void setChangedAt(Long changedAt) { this.changedAt = changedAt; }
}
