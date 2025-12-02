package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.RestaurantResponse;
import com.restaurant.restaurant_api.dto.TableResponse;
import com.restaurant.restaurant_api.service.RestaurantService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/{id}")
    public RestaurantResponse getRestaurant(@PathVariable Long id) {
        return restaurantService.getRestaurantById(id);
    }

    @GetMapping("/{id}/availability")
    public List<TableResponse> getAvailability(
            @PathVariable Long id,
            @RequestParam LocalDate date) {
        return restaurantService.getAvailableTablesOnDate(id, date);
    }
}
