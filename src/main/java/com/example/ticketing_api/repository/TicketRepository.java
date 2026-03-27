package com.example.ticketing_api.repository;

import com.example.ticketing_api.entity.Ticket;
import com.example.ticketing_api.entity.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket,Long> {
    Page<Ticket> findByUserId(Long userId, Pageable pageable);
    Page<Ticket> findByUserIdAndStatus(Long userId, TicketStatus status, Pageable pageable);
    Page<Ticket> findByStatus(TicketStatus status, Pageable pageable);
    Page<Ticket> findByEventId(Long eventId, Pageable pageable);
    Page<Ticket> findByEventIdAndStatus(Long eventId, TicketStatus status, Pageable pageable);
    long countByStatus(TicketStatus status);
    long countByEventIdAndStatus(Long eventId, TicketStatus status);
}
