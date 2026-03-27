package com.example.ticketing_api.service;

import com.example.ticketing_api.dto.*;
import com.example.ticketing_api.entity.Event;
import com.example.ticketing_api.entity.EventStatus;
import com.example.ticketing_api.exception.BadRequestException;
import com.example.ticketing_api.exception.ResourceNotFoundException;
import com.example.ticketing_api.repository.EventRepository;
import com.example.ticketing_api.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;

    public EventResponse create(EventRequest request) {
        if (eventRepository.existsByName(request.getName())) {
            throw new BadRequestException("Event name must be unique");
        }

        Event event = Event.builder()
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .location(request.getLocation())
                .eventDate(request.getEventDate())
                .capacity(request.getCapacity())
                .availableTickets(request.getCapacity())
                .ticketPrice(request.getTicketPrice())
                .status(request.getStatus())
                .build();

        return toResponse(eventRepository.save(event));
    }

    public PagedResponse<EventResponse> getAll(
            int page,
            int limit,
            String keyword,
            String category,
            String status,
            LocalDateTime fromDate,
            LocalDateTime toDate
    ) {
        Pageable pageable = PageRequest.of(page, limit, Sort.by("eventDate").ascending());

        Page<Event> result;
        if (status != null && fromDate != null && toDate != null) {
            result = eventRepository.findByNameContainingIgnoreCaseAndCategoryContainingIgnoreCaseAndStatusAndEventDateBetween(
                    keyword == null ? "" : keyword,
                    category == null ? "" : category,
                    EventStatus.valueOf(status.toUpperCase()),
                    fromDate,
                    toDate,
                    pageable
            );
        } else {
            result = eventRepository.findByNameContainingIgnoreCaseAndCategoryContainingIgnoreCase(
                    keyword == null ? "" : keyword,
                    category == null ? "" : category,
                    pageable
            );
        }

        return PagedResponse.<EventResponse>builder()
                .data(result.getContent().stream().map(this::toResponse).toList())
                .currentPage(result.getNumber())
                .totalPages(result.getTotalPages())
                .totalItems(result.getTotalElements())
                .limit(result.getSize())
                .build();
    }

    public EventResponse update(Long id, EventRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if (LocalDateTime.now().isAfter(event.getEventDate())) {
            throw new BadRequestException("Event that has started cannot be updated");
        }

        event.setName(request.getName());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory());
        event.setLocation(request.getLocation());
        event.setEventDate(request.getEventDate());
        event.setTicketPrice(request.getTicketPrice());
        event.setStatus(request.getStatus());

        int booked = event.getCapacity() - event.getAvailableTickets();
        if (request.getCapacity() < booked) {
            throw new BadRequestException("Capacity cannot be less than sold tickets");
        }

        event.setCapacity(request.getCapacity());
        event.setAvailableTickets(request.getCapacity() - booked);

        return toResponse(eventRepository.save(event));
    }

    public void delete(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if ((event.getCapacity() - event.getAvailableTickets()) > 0) {
            throw new BadRequestException("Event with sold tickets cannot be deleted");
        }

        eventRepository.delete(event);
    }

    private EventResponse toResponse(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .name(event.getName())
                .description(event.getDescription())
                .category(event.getCategory())
                .location(event.getLocation())
                .eventDate(event.getEventDate())
                .capacity(event.getCapacity())
                .availableTickets(event.getAvailableTickets())
                .ticketPrice(event.getTicketPrice())
                .status(event.getStatus())
                .build();
    }
}
