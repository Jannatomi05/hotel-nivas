package com.example.hms.controller;

import com.example.hms.entity.Maintenance;
import com.example.hms.entity.Payment;
import com.example.hms.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/occupancy")
    public Map<String, Object> occupancy(@RequestParam String date) {
        return reportService.occupancyReport(LocalDate.parse(date));
    }

    @GetMapping("/payments")
    public List<Payment> payments(@RequestParam String date) {
        return reportService.paymentsReport(LocalDate.parse(date));
    }

    @GetMapping("/outstanding")
    public List<Map<String, Object>> outstanding() {
        return reportService.outstandingReport();
    }

    @GetMapping("/maintenance")
    public List<Maintenance> maintenance() {
        return reportService.maintenanceReport();
    }
}
