package com.restaurant.controller;

import com.restaurant.model.dto.response.AvailabilityResponse;
import com.restaurant.model.dto.response.SuccessResponse;
import com.restaurant.service.AvailabilityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/availability")
@RequiredArgsConstructor
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    /**
     * 检查餐厅可用性
     * GET /api/availability/restaurant/{restaurantId}?date=2024-01-01&guests=4
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<SuccessResponse<AvailabilityResponse>> checkRestaurantAvailability(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam Integer guests) {
        log.info("GET /api/availability/restaurant/{}?date={}&guests={} - Checking availability",
                restaurantId, date, guests);
        AvailabilityResponse availability = availabilityService.checkAvailability(restaurantId, date, guests);
        return ResponseEntity.ok(SuccessResponse.of("Availability checked successfully", availability));
    }

    /**
     * 检查所有餐厅的可用性
     * GET /api/availability?date=2024-01-01&guests=4
     */
    @GetMapping
    public ResponseEntity<SuccessResponse<List<AvailabilityResponse>>> checkAllRestaurantsAvailability(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam Integer guests) {
        log.info("GET /api/availability?date={}&guests={} - Checking all restaurants availability",
                date, guests);
        List<AvailabilityResponse> availabilityList = availabilityService.getAllRestaurantsAvailability(date, guests);
        return ResponseEntity.ok(SuccessResponse.of("Availability checked successfully", availabilityList));
    }
}
