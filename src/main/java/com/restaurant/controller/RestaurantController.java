package com.restaurant.controller;

import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.RestaurantTableResponse;
import com.restaurant.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {
    
    private final RestaurantService restaurantService;
    
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurant(@PathVariable Long id) {
        RestaurantResponse restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(restaurant);
    }
    
    @GetMapping("/{id}/tables")
    public ResponseEntity<List<RestaurantTableResponse>> getRestaurantTables(
            @PathVariable Long id) {
        List<RestaurantTableResponse> tables = restaurantService.getRestaurantTables(id);
        return ResponseEntity.ok(tables);
    }
    
    @GetMapping("/{id}/availability")
    public ResponseEntity<List<AvailabilityResponse>> checkAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<AvailabilityResponse> availability = restaurantService.checkAvailability(id, date);
        return ResponseEntity.ok(availability);
    }
}