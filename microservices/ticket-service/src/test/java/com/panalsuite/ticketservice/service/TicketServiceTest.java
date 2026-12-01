package com.panalsuite.ticketservice.service;

import com.panalsuite.ticketservice.dto.StatusChangeRequest;
import com.panalsuite.ticketservice.model.Category;
import com.panalsuite.ticketservice.model.Priority;
import com.panalsuite.ticketservice.model.Ticket;
import com.panalsuite.ticketservice.model.TicketStatus;
import com.panalsuite.ticketservice.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TicketServiceTest {

    private TicketRepository ticketRepository;
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        ticketRepository = mock(TicketRepository.class);
        ticketService = new TicketService(ticketRepository);
        // save() returns the same ticket it receives
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void createAssignsNextIdAndOpenStatus() {
        // Arrange
        when(ticketRepository.findAllIds()).thenReturn(List.of("PS-1001", "PS-1120"));

        // Act
        Ticket created = ticketService.create(newTicket());

        // Assert
        assertEquals("PS-1121", created.getId());
        assertEquals(TicketStatus.OPEN, created.getStatus());
        assertEquals(1, created.getHistory().size());
    }

    @Test
    void changeStatusAddsHistoryEntry() {
        Ticket ticket = newTicket();
        ticket.setId("PS-1001");
        ticket.setStatus(TicketStatus.OPEN);
        when(ticketRepository.findById("PS-1001")).thenReturn(Optional.of(ticket));

        Ticket updated = ticketService.changeStatus("PS-1001",
                new StatusChangeRequest(TicketStatus.IN_PROGRESS, "Diego Fuentes"));

        assertEquals(TicketStatus.IN_PROGRESS, updated.getStatus());
        assertEquals(TicketStatus.OPEN, updated.getHistory().get(0).getFromStatus());
    }

    @Test
    void deleteUnknownTicketReturnsNotFound() {
        when(ticketRepository.existsById("PS-9999")).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> ticketService.delete("PS-9999"));
        verify(ticketRepository, never()).deleteById(any());
    }

    private Ticket newTicket() {
        Ticket ticket = new Ticket();
        ticket.setTitle("Caja no imprime boletas");
        ticket.setDescription("La impresora de la caja no responde.");
        ticket.setCategory(Category.STORE);
        ticket.setPriority(Priority.HIGH);
        ticket.setBranch("Sucursal Alameda");
        ticket.setRequesterEmail("solicitante@panalsuite.test");
        ticket.setRequesterName("Camila Rojas");
        return ticket;
    }
}
