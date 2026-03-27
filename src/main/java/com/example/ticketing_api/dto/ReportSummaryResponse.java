package com.example.ticketing_api.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ReportSummaryResponse {
    private long totalEvents;
    private long totalTicketsSold;
    private long totalTicketsCancelled;
    private BigDecimal totalRevenue;
}
