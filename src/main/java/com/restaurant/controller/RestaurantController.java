package com.restaurant.controller;

import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.service.RestaurantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // 1. Functional Requirement: Get List of Restaurants
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    // 2. Functional Requirement: Get Restaurant Details (with Tables)
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantDetails(@PathVariable Long id) {
        RestaurantResponse response = restaurantService.getRestaurantDetails(id);
        return ResponseEntity.ok(response);
    }

    // Optional: Endpoints for Table availability can be added here
}