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

/**
 * REST controller for restaurant-related endpoints.
 * Handles restaurant listing, details, and table availability checking.
 * GET endpoints are publicly accessible; other operations require authentication.
 */
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    /**
     * Get list of all restaurants.
     * For MANAGER role, returns only their assigned restaurant.
     * Public endpoint (no authentication required).
     * 
     * @return List of all restaurants
     */
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> responses = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(responses);
    }

    /**
     * Get detailed information about a specific restaurant including its tables.
     * MANAGER role can only access their assigned restaurant.
     * Public endpoint (no authentication required).
     * 
     * @param id Restaurant ID
     * @return Restaurant details with tables
     */
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantDetails(@PathVariable Long id) {
        RestaurantResponse response = restaurantService.getRestaurantDetails(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Check table availability for a specific date and time.
     * Returns list of tables with availability status (available/unavailable).
     * MANAGER role can only check availability for their assigned restaurant.
     * Public endpoint (no authentication required).
     * 
     * @param id Restaurant ID
     * @param date Date to check availability for (ISO format: yyyy-MM-dd)
     * @param time Time to check availability for (ISO format: HH:mm)
     * @return List of tables with availability status
     */
    @GetMapping("/{id}/availability")
    public ResponseEntity<List<RestaurantTableResponse>> getAvailableTables(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time) {

        List<RestaurantTableResponse> tables = restaurantService.getAvailableTables(id, date, time);
        return ResponseEntity.ok(tables);
    }
}