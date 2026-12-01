package com.panalsuite.ticketservice.repository;

import com.panalsuite.ticketservice.model.Ticket;
import com.panalsuite.ticketservice.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, String> {

    List<Ticket> findByStatusOrderByUpdatedAtDesc(TicketStatus status);

    List<Ticket> findAllByOrderByUpdatedAtDesc();

    /** All ids, used to calculate the next "PS-xxxx" id. */
    @Query("select t.id from Ticket t")
    List<String> findAllIds();
}
