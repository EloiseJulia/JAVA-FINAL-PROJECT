package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.response.reservation.AvailabilityResponse;
import jakarta.validation.constraints.Future;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Controller for checking restaurant and table availability
 */
@RestController
@RequestMapping("/api/availability")
public class AvailabilityController {

    @GetMapping("/restaurants/{restaurantId}")
    public ResponseEntity<AvailabilityResponse> checkRestaurantAvailability(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time,
            @RequestParam int numberOfGuests) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/tables/{restaurantId}")
    public ResponseEntity<List<AvailabilityResponse.TableAvailability>> getAvailableTables(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Future LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time,
            @RequestParam int numberOfGuests) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/restaurants/{restaurantId}/time-slots")
    public ResponseEntity<List<LocalTime>> getAvailableTimeSlots(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam int numberOfGuests) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
