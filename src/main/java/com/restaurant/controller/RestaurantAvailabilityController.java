package com.restaurant.controller;

import com.restaurant.service.AvailabilityService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantAvailabilityController {

    private final AvailabilityService availabilityService;

    public RestaurantAvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @GetMapping("/{id}/availability")
    public List<LocalDateTime> getAvailability(@PathVariable Long id,
            @RequestParam LocalDate date) {
        return availabilityService.getAvailableSlots(id, date);
    }
}