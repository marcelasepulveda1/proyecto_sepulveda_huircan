package com.panalsuite.ticketservice.controller;

import com.panalsuite.ticketservice.dto.StatusChangeRequest;
import com.panalsuite.ticketservice.model.Ticket;
import com.panalsuite.ticketservice.model.TicketStatus;
import com.panalsuite.ticketservice.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tickets")
@Tag(name = "Tickets", description = "CRUD de tickets de las sucursales")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    @Operation(summary = "Lista los tickets (opcional: filtrar por status)")
    public List<Ticket> findAll(@RequestParam(required = false) TicketStatus status) {
        return ticketService.findAll(status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un ticket por id")
    public Ticket findById(@PathVariable String id) {
        return ticketService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un ticket")
    public Ticket create(@Valid @RequestBody Ticket ticket) {
        return ticketService.create(ticket);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un ticket completo")
    public Ticket update(@PathVariable String id, @Valid @RequestBody Ticket ticket) {
        return ticketService.update(id, ticket);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Cambia solo el status y lo registra en el historial")
    public Ticket changeStatus(@PathVariable String id, @Valid @RequestBody StatusChangeRequest request) {
        return ticketService.changeStatus(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un ticket")
    public void delete(@PathVariable String id) {
        ticketService.delete(id);
    }
}
