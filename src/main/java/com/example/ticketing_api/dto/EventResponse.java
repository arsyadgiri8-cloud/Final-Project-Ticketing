package com.example.ticketing_api.dto;

import com.example.ticketing_api.entity.EventStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class EventResponse {
    private Long id;
    private String name;
    private String description;
    private String category;
    private String location;
    private LocalDateTime eventDate;
    private Integer capacity;
    private Integer availableTickets;
    private BigDecimal ticketPrice;
    private EventStatus status;
}
