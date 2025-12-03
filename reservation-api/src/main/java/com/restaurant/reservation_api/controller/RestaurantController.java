package com.restaurant.reservation_api.controller;


import com.restaurant.reservation_api.dto.request.AvailabilityRequest;
import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantTableResponse;
import com.restaurant.reservation_api.service.RestaurantService;
import com.restaurant.reservation_api.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.restaurant.reservation_api.dto.request.CreateTableRequest;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    
    private final RestaurantService restaurantService;
    private final ReservationService reservationService;
    
    @Autowired
    public RestaurantController(RestaurantService restaurantService,
                                ReservationService reservationService) {
        this.restaurantService = restaurantService;
        this.reservationService = reservationService;
    }
    
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse response = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        RestaurantResponse response = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/tables")
    public ResponseEntity<List<RestaurantTableResponse>> getRestaurantTables(
            @PathVariable Long id) {
        List<RestaurantTableResponse> tables = restaurantService.getRestaurantTables(id);
        return ResponseEntity.ok(tables);
    }
    
    @PostMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponse> checkAvailability(
            @PathVariable Long id,
            @Valid @RequestBody AvailabilityRequest request) {
        AvailabilityResponse response = reservationService.checkAvailability(
            id, request.getDate(), request.getTime(), request.getNumberOfGuests());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{restaurantId}/tables")
    public ResponseEntity<RestaurantTableResponse> addTableToRestaurant(
        @PathVariable Long restaurantId,
        @Valid @RequestBody CreateTableRequest request) {
    RestaurantTableResponse response = restaurantService.addTableToRestaurant(restaurantId, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
}

