package com.panalsuite.ticketservice.service;

import com.panalsuite.ticketservice.dto.StatusChangeRequest;
import com.panalsuite.ticketservice.model.HistoryEntry;
import com.panalsuite.ticketservice.model.Ticket;
import com.panalsuite.ticketservice.model.TicketStatus;
import com.panalsuite.ticketservice.repository.TicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Business logic of the tickets microservice. */
@Service
public class TicketService {

    static final String ID_PREFIX = "PS-";
    static final int FIRST_NUMBER = 1001;

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public List<Ticket> findAll(TicketStatus status) {
        return status == null
                ? ticketRepository.findAllByOrderByUpdatedAtDesc()
                : ticketRepository.findByStatusOrderByUpdatedAtDesc(status);
    }

    public Ticket findById(String id) {
        return ticketRepository.findById(id).orElseThrow(() -> notFound(id));
    }

    /** Creates a ticket. If the app already sent an id (created offline), that id is kept. */
    public Ticket create(Ticket ticket) {
        long now = System.currentTimeMillis();
        if (ticket.getId() == null || ticket.getId().isBlank()) {
            ticket.setId(nextId());
        } else if (ticketRepository.existsById(ticket.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El ticket " + ticket.getId() + " ya existe");
        }
        if (ticket.getStatus() == null) {
            ticket.setStatus(TicketStatus.OPEN);
        }
        if (ticket.getCreatedAt() == null) {
            ticket.setCreatedAt(now);
        }
        ticket.setUpdatedAt(now);
        if (ticket.getHistory().isEmpty()) {
            ticket.getHistory().add(new HistoryEntry(
                    null, ticket.getStatus(), ticket.getRequesterName(), ticket.getCreatedAt()));
        }
        return ticketRepository.save(ticket);
    }

    /** Replaces the whole ticket (PUT). */
    public Ticket update(String id, Ticket changes) {
        Ticket ticket = findById(id);
        ticket.setTitle(changes.getTitle());
        ticket.setDescription(changes.getDescription());
        ticket.setCategory(changes.getCategory());
        ticket.setPriority(changes.getPriority());
        ticket.setStatus(changes.getStatus() == null ? ticket.getStatus() : changes.getStatus());
        ticket.setBranch(changes.getBranch());
        ticket.setRequesterEmail(changes.getRequesterEmail());
        ticket.setRequesterName(changes.getRequesterName());
        ticket.setResolverTeam(changes.getResolverTeam());
        ticket.setAssigneeEmail(changes.getAssigneeEmail());
        ticket.setAssigneeName(changes.getAssigneeName());
        if (!changes.getHistory().isEmpty()) {
            ticket.setHistory(changes.getHistory());
        }
        ticket.setUpdatedAt(System.currentTimeMillis());
        return ticketRepository.save(ticket);
    }

    /** Changes only the status (PATCH) and records it in the history. */
    public Ticket changeStatus(String id, StatusChangeRequest request) {
        Ticket ticket = findById(id);
        if (ticket.getStatus() == request.status()) {
            return ticket;
        }
        long now = System.currentTimeMillis();
        ticket.getHistory().add(new HistoryEntry(ticket.getStatus(), request.status(), request.changedBy(), now));
        ticket.setStatus(request.status());
        ticket.setUpdatedAt(now);
        return ticketRepository.save(ticket);
    }

    public void delete(String id) {
        if (!ticketRepository.existsById(id)) {
            throw notFound(id);
        }
        ticketRepository.deleteById(id);
    }

    /** Next id: PS- followed by the highest number in use + 1. */
    String nextId() {
        int max = ticketRepository.findAllIds().stream()
                .filter(id -> id.startsWith(ID_PREFIX))
                .map(id -> id.substring(ID_PREFIX.length()))
                .filter(number -> number.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(FIRST_NUMBER - 1);
        return ID_PREFIX + (max + 1);
    }

    private ResponseStatusException notFound(String id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket " + id + " no existe");
    }
}
