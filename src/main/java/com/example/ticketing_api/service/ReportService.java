package com.example.ticketing_api.service;

import com.example.ticketing_api.dto.EventReportResponse;
import com.example.ticketing_api.dto.ReportSummaryResponse;
import com.example.ticketing_api.entity.Event;
import com.example.ticketing_api.entity.TicketStatus;
import com.example.ticketing_api.exception.ResourceNotFoundException;
import com.example.ticketing_api.repository.EventRepository;
import com.example.ticketing_api.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;

    public ReportSummaryResponse getSummary() {
        long sold = ticketRepository.countByStatus(TicketStatus.BOOKED);
        long cancelled = ticketRepository.countByStatus(TicketStatus.CANCELLED);

        BigDecimal revenue = ticketRepository.findAll().stream()
                .filter(ticket -> ticket.getStatus() == TicketStatus.BOOKED)
                .map(ticket -> ticket.getTotalPrice())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return ReportSummaryResponse.builder()
                .totalEvents(eventRepository.count())
                .totalTicketsSold(sold)
                .totalTicketsCancelled(cancelled)
                .totalRevenue(revenue)
                .build();
    }

    public EventReportResponse getEventReport(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        long sold = ticketRepository.countByEventIdAndStatus(eventId, TicketStatus.BOOKED);
        long cancelled = ticketRepository.countByEventIdAndStatus(eventId, TicketStatus.CANCELLED);

        BigDecimal revenue = ticketRepository.findAll().stream()
                .filter(ticket -> ticket.getEvent().getId().equals(eventId))
                .filter(ticket -> ticket.getStatus() == TicketStatus.BOOKED)
                .map(ticket -> ticket.getTotalPrice())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return EventReportResponse.builder()
                .eventId(event.getId())
                .eventName(event.getName())
                .ticketsSold(sold)
                .ticketsCancelled(cancelled)
                .revenue(revenue)
                .remainingTickets(event.getAvailableTickets())
                .build();
    }

}
