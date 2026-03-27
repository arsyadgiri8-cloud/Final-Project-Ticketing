package com.example.ticketing_api.controller;

import com.example.ticketing_api.dto.PagedResponse;
import com.example.ticketing_api.dto.TicketBookingRequest;
import com.example.ticketing_api.dto.TicketResponse;
import com.example.ticketing_api.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    public TicketResponse book(
            Authentication authentication,
            @Valid @RequestBody TicketBookingRequest request
    ) {
        return ticketService.book(authentication, request);
    }

    @GetMapping
    public PagedResponse<TicketResponse> getTickets(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long eventId
    ) {
        return ticketService.getTickets(authentication, page, limit, status, eventId);
    }

    @GetMapping("/{id}")
    public TicketResponse getById(
            Authentication authentication,
            @PathVariable Long id
    ) {
        return ticketService.getById(authentication, id);
    }

    @PatchMapping("/{id}")
    public TicketResponse cancel(
            Authentication authentication,
            @PathVariable Long id
    ) {
        return ticketService.cancel(authentication, id);
    }
}
