package com.example.ticketing_api.dto;

import com.example.ticketing_api.entity.EventStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class EventRequest {
    @NotBlank
    private String name;

    @NotBlank
    private String description;

    @NotBlank
    private String category;

    @NotBlank
    private String location;

    @NotNull
    @Future
    private LocalDateTime eventDate;

    @NotNull
    @PositiveOrZero
    private Integer capacity;

    @NotNull
    @PositiveOrZero
    private BigDecimal ticketPrice;

    @NotNull
    private EventStatus status;
}
