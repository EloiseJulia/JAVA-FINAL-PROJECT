package com.restaurant.controller;

import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.service.ReservationService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/restaurants")
public class AvailabilityController {

    private final ReservationService reservationService;

    public AvailabilityController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/{restaurantId}/availability")
    public ResponseEntity<AvailabilityResponse> getRestaurantAvailability(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        AvailabilityResponse response = reservationService.getRestaurantAvailability(restaurantId, date);
        return ResponseEntity.ok(response);
    }
}

