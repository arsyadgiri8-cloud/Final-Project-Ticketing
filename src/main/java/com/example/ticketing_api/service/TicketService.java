package com.example.ticketing_api.service;

import com.example.ticketing_api.dto.PagedResponse;
import com.example.ticketing_api.dto.TicketBookingRequest;
import com.example.ticketing_api.dto.TicketResponse;
import com.example.ticketing_api.entity.Event;
import com.example.ticketing_api.entity.EventStatus;
import com.example.ticketing_api.entity.Role;
import com.example.ticketing_api.entity.Ticket;
import com.example.ticketing_api.entity.TicketStatus;
import com.example.ticketing_api.entity.User;
import com.example.ticketing_api.exception.BadRequestException;
import com.example.ticketing_api.exception.ResourceNotFoundException;
import com.example.ticketing_api.repository.EventRepository;
import com.example.ticketing_api.repository.TicketRepository;
import com.example.ticketing_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public TicketResponse book(Authentication authentication, TicketBookingRequest request) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if (event.getStatus() == EventStatus.FINISHED) {
            throw new BadRequestException("Cannot book ticket for finished event");
        }

        if (event.getAvailableTickets() < request.getQuantity()) {
            throw new BadRequestException("Not enough tickets available");
        }

        event.setAvailableTickets(event.getAvailableTickets() - request.getQuantity());
        eventRepository.save(event);

        BigDecimal totalPrice = event.getTicketPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        Ticket ticket = Ticket.builder()
                .ticketCode("TCK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .quantity(request.getQuantity())
                .totalPrice(totalPrice)
                .status(TicketStatus.BOOKED)
                .bookedAt(LocalDateTime.now())
                .user(user)
                .event(event)
                .build();

        return toResponse(ticketRepository.save(ticket));
    }

    public PagedResponse<TicketResponse> getTickets(
            Authentication authentication,
            int page,
            int limit,
            String status,
            Long eventId
    ) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Pageable pageable = PageRequest.of(page, limit, Sort.by("bookedAt").descending());
        Page<Ticket> result;

        boolean isAdmin = user.getRole() == Role.ADMIN;
        TicketStatus ticketStatus = status != null ? TicketStatus.valueOf(status.toUpperCase()) : null;

        if (isAdmin) {
            if (eventId != null && ticketStatus != null) {
                result = ticketRepository.findByEventIdAndStatus(eventId, ticketStatus, pageable);
            } else if (eventId != null) {
                result = ticketRepository.findByEventId(eventId, pageable);
            } else if (ticketStatus != null) {
                result = ticketRepository.findByStatus(ticketStatus, pageable);
            } else {
                result = ticketRepository.findAll(pageable);
            }
        } else {
            if (ticketStatus != null) {
                result = ticketRepository.findByUserIdAndStatus(user.getId(), ticketStatus, pageable);
            } else {
                result = ticketRepository.findByUserId(user.getId(), pageable);
            }
        }

        return PagedResponse.<TicketResponse>builder()
                .data(result.getContent().stream().map(this::toResponse).toList())
                .currentPage(result.getNumber())
                .totalPages(result.getTotalPages())
                .totalItems(result.getTotalElements())
                .limit(result.getSize())
                .build();
    }

    public TicketResponse getById(Authentication authentication, Long id) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        boolean isAdmin = user.getRole() == Role.ADMIN;
        boolean isOwner = ticket.getUser().getId().equals(user.getId());

        if (!isAdmin && !isOwner) {
            throw new BadRequestException("You cannot access this ticket");
        }

        return toResponse(ticket);
    }

    public TicketResponse cancel(Authentication authentication, Long id) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        boolean isAdmin = user.getRole() == Role.ADMIN;
        boolean isOwner = ticket.getUser().getId().equals(user.getId());

        if (!isAdmin && !isOwner) {
            throw new BadRequestException("You cannot cancel this ticket");
        }

        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new BadRequestException("Ticket already cancelled");
        }

        ticket.setStatus(TicketStatus.CANCELLED);
        ticket.setCancelledAt(LocalDateTime.now());

        Event event = ticket.getEvent();
        event.setAvailableTickets(event.getAvailableTickets() + ticket.getQuantity());
        eventRepository.save(event);

        return toResponse(ticketRepository.save(ticket));
    }

    private TicketResponse toResponse(Ticket ticket) {
        return TicketResponse.builder()
                .id(ticket.getId())
                .ticketCode(ticket.getTicketCode())
                .customerName(ticket.getUser().getFullName())
                .eventName(ticket.getEvent().getName())
                .quantity(ticket.getQuantity())
                .totalPrice(ticket.getTotalPrice())
                .status(ticket.getStatus())
                .bookedAt(ticket.getBookedAt())
                .cancelledAt(ticket.getCancelledAt())
                .build();
    }
}
