package com.example.ticketing_api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class TicketBookingRequest {
    @NotNull
    private Long eventId;

    @NotNull
    @Positive
    private Integer quantity;
}
