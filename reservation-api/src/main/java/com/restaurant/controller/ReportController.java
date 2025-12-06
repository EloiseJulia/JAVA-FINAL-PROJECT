package com.restaurant.controller;

import com.restaurant.dto.response.MonthlyReportResponse;
import com.restaurant.service.ReservationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@SecurityRequirement(name = "bearerAuth")
public class ReportController {

    private final ReservationService reservationService;

    public ReportController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/monthly")
    public List<MonthlyReportResponse> getMonthlyReport() {
        return reservationService.getMonthlyReport();
    }
}
