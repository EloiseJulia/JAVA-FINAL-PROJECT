// controller/RestaurantController.java
package com.restaurant.controller;

import com.restaurant.dto.response.*;
import com.restaurant.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/restaurants")
@RequiredArgsConstructor
public class RestaurantController {
    private final RestaurantService restaurantService;

    @GetMapping
    public List<RestaurantResponse> list() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/{id}")
    public RestaurantDetailResponse detail(@PathVariable Long id) {
        return restaurantService.getRestaurantDetail(id);
    }

    @GetMapping("/{id}/availability")
    public List<SlotAvailability> availability(
            @PathVariable Long id,
            @RequestParam LocalDate date) {
        return restaurantService.getAvailability(id, date);
    }
}