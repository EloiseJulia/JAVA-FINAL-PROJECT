// src/main/java/com/restaurant/reservation_api/controller/RestaurantController.java
package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.AvailabilityDTO;
import com.restaurant.reservation_api.dto.RestaurantDTO;
import com.restaurant.reservation_api.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for restaurant endpoints.
 */
@RestController
@RequestMapping("/restaurants")
@RequiredArgsConstructor
public class RestaurantController {
    private final RestaurantService restaurantService;

    @GetMapping
    public List<RestaurantDTO> getAll() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/{id}")
    public RestaurantDTO getById(@PathVariable Long id) {
        return restaurantService.getRestaurantById(id);
    }

    @GetMapping("/{id}/availability")
    public AvailabilityDTO getAvailability(@PathVariable Long id, @RequestParam LocalDate date) {
        return restaurantService.getAvailability(id, date);
    }
}