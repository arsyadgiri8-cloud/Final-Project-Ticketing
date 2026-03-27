package com.example.ticketing_api.controller;

import com.example.ticketing_api.dto.EventReportResponse;
import com.example.ticketing_api.dto.ReportSummaryResponse;
import com.example.ticketing_api.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ReportSummaryResponse summary() {
        return reportService.getSummary();
    }

    @GetMapping("/event/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EventReportResponse eventReport(@PathVariable Long id) {
        return reportService.getEventReport(id);
    }
}
