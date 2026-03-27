package com.example.ticketing_api.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class EventReportResponse {

    private Long eventId;
    private String eventName;
    private long ticketsSold;
    private long ticketsCancelled;
    private BigDecimal revenue;
    private int remainingTickets;
}
