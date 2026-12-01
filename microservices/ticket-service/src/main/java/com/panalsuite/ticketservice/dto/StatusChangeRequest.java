package com.panalsuite.ticketservice.dto;

import com.panalsuite.ticketservice.model.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Body of PATCH /api/v1/tickets/{id}/status. */
public record StatusChangeRequest(
        @NotNull TicketStatus status,
        @NotBlank String changedBy
) {
}
