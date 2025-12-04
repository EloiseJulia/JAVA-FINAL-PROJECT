package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.CreateRestaurantRequest;
import com.restaurant.reservationapi.dto.request.CreateTableRequest; // Newly added
import com.restaurant.reservationapi.dto.response.*;
import com.restaurant.reservationapi.service.RestaurantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody CreateRestaurantRequest request) {
        return new ResponseEntity<>(restaurantService.createRestaurant(request), HttpStatus.CREATED);
    }

    // --- Newly added: Create Table Endpoint (Key fix for S2 404 error) ---
    @PostMapping("/{restaurantId}/tables")
    public ResponseEntity<TableSummaryResponse> createTable(
            @PathVariable Long restaurantId,
            @Valid @RequestBody CreateTableRequest request) {
        return new ResponseEntity<>(restaurantService.createTable(restaurantId, request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> findAllRestaurants() {
        return ResponseEntity.ok(restaurantService.findAllRestaurants());
    }

    @GetMapping("/{restaurantId}")
    public ResponseEntity<RestaurantResponse> findRestaurantById(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(restaurantService.findRestaurantById(restaurantId));
    }

    @GetMapping("/{restaurantId}/availability")
    public ResponseEntity<List<TableAvailabilityResponse>> checkAvailability(
            @PathVariable Long restaurantId,
            @RequestParam LocalDate date) {
        return ResponseEntity.ok(restaurantService.checkAvailability(restaurantId, date));
    }
}