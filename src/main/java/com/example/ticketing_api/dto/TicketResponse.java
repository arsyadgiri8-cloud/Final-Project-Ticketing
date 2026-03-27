package com.example.ticketing_api.dto;

import com.example.ticketing_api.entity.TicketStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TicketResponse {
    private Long id;
    private String ticketCode;
    private String customerName;
    private String eventName;
    private Integer quantity;
    private BigDecimal totalPrice;
    private TicketStatus status;
    private LocalDateTime bookedAt;
    private LocalDateTime cancelledAt;
}
