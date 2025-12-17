package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantTableResponse;
import com.restaurant.reservation_api.service.RestaurantService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// Restaurant controller: handles restaurant list, details, and availability queries (GET endpoints are public)
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // Get all restaurants list (MANAGER can only see own restaurant, public endpoint)
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> responses = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(responses);
    }

    // Get restaurant details including all tables (MANAGER can only access own restaurant, public endpoint)
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantDetails(@PathVariable Long id) {
        RestaurantResponse response = restaurantService.getRestaurantDetails(id);
        return ResponseEntity.ok(response);
    }

    // Check table availability for date and time (returns all tables with availability status, MANAGER can only query own restaurant, public endpoint)
    @GetMapping("/{id}/availability")
    public ResponseEntity<List<RestaurantTableResponse>> getAvailableTables(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time) {

        List<RestaurantTableResponse> tables = restaurantService.getAvailableTables(id, date, time);
        return ResponseEntity.ok(tables);
    }
}