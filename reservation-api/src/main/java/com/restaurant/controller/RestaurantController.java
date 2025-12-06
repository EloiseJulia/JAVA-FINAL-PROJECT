package com.restaurant.controller;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.request.CreateTableRequest;
import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.service.AvailabilityService;
import com.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for restaurant management endpoints.
 */
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final AvailabilityService availabilityService;

    public RestaurantController(RestaurantService restaurantService,
                               AvailabilityService availabilityService) {
        this.restaurantService = restaurantService;
        this.availabilityService = availabilityService;
    }

    /**
     * Get all restaurants.
     * GET /api/restaurants
     */
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    /**
     * Get restaurant by ID with full details.
     * GET /api/restaurants/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        RestaurantResponse restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(restaurant);
    }

    /**
     * Create a new restaurant.
     * POST /api/restaurants
     */
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse restaurant = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurant);
    }

    /**
     * Get all tables for a restaurant.
     * GET /api/restaurants/{id}/tables
     */
    @GetMapping("/{id}/tables")
    public ResponseEntity<List<TableResponse>> getRestaurantTables(@PathVariable Long id) {
        List<TableResponse> tables = restaurantService.getRestaurantTables(id);
        return ResponseEntity.ok(tables);
    }

    /**
     * Add a table to a restaurant.
     * POST /api/restaurants/{id}/tables
     */
    @PostMapping("/{id}/tables")
    public ResponseEntity<TableResponse> addTableToRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody CreateTableRequest request) {
        TableResponse table = restaurantService.addTableToRestaurant(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(table);
    }

    /**
     * Check restaurant availability for a specific date.
     * GET /api/restaurants/{id}/availability?date=2025-12-01
     */
    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponse> getAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Integer partySize) {
        
        AvailabilityResponse availability;
        if (partySize != null && partySize > 0) {
            availability = availabilityService.getAvailabilityForPartySize(id, date, partySize);
        } else {
            availability = availabilityService.getAvailability(id, date);
        }
        
        return ResponseEntity.ok(availability);
    }
}
