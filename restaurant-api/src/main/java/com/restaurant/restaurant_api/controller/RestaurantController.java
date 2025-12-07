package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.request.restaurant.CreateRestaurantRequest;
import com.restaurant.restaurant_api.dto.request.restaurant.UpdateRestaurantRequest;
import com.restaurant.restaurant_api.dto.response.restaurant.RestaurantResponse;
import com.restaurant.restaurant_api.dto.response.restaurant.RestaurantSummaryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for restaurant management operations
 */
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    @GetMapping
    public ResponseEntity<List<RestaurantSummaryResponse>> getAllRestaurants() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponse> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRestaurantRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}