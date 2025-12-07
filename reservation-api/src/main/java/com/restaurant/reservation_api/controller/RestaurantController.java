package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.AvailabilityRequest;
import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.request.CreateTableRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.service.RestaurantService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@Validated
public class RestaurantController {
    
    private static final Logger logger = LoggerFactory.getLogger(RestaurantController.class);
    
    private final RestaurantService restaurantService;
    
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }
    
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        logger.info("GET /api/restaurants - Fetching all restaurants");
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        logger.info("GET /api/restaurants/{} - Fetching restaurant details", id);
        RestaurantResponse restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(restaurant);
    }
    
    @PostMapping
    public ResponseEntity<Restaurant> createRestaurant(@Valid @RequestBody CreateRestaurantRequest request) {
        logger.info("POST /api/restaurants - Creating new restaurant: {}", request.getName());
        Restaurant restaurant = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurant);
    }
    
    @PostMapping("/tables")
    public ResponseEntity<RestaurantTable> addTableToRestaurant(@Valid @RequestBody CreateTableRequest request) {
        logger.info("POST /api/restaurants/tables - Adding table to restaurant: {}", 
                     request.getRestaurantId());
        RestaurantTable table = restaurantService.addTableToRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(table);
    }
    
    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponse> checkAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam Integer partySize) {
        
        logger.info("GET /api/restaurants/{}/availability?date={}&partySize={} - Checking availability", 
                     id, date, partySize);
        
        AvailabilityResponse availability = restaurantService.checkAvailability(id, date, partySize);
        return ResponseEntity.ok(availability);
    }
    
    @PostMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponse> checkAvailabilityWithBody(
            @PathVariable Long id,
            @Valid @RequestBody AvailabilityRequest request) {
        
        logger.info("POST /api/restaurants/{}/availability - Checking availability with request body", id);
        
        AvailabilityResponse availability = restaurantService.checkAvailability(
                id, request.getDate(), request.getPartySize());
        return ResponseEntity.ok(availability);
    }
}