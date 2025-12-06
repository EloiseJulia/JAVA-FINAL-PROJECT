package com.restaurant.reservation_api.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.cglib.core.Local;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.AvailableTableResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.model.RestaurantModel;
import com.restaurant.reservation_api.service.RestaurantService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/RestaurantModel")
public class RestaurantController {

    private final RestaurantService restaurantService;

    private RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // View all restaurants - GET /api/restaurants
    @GetMapping
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    // View restaurant details(including tables) - GET /api/restaurants/{id}
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        RestaurantResponse response = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(response);
    }

    // Create new restaurant - POST /api/restaurants
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse created = restaurantService.CreateRestaurant(request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    // Check restaurant availability for a specific date - GET
    // /api/restaurants/1/available-tables?date=2025-12-25&guestCount=4
    @GetMapping("/{restaurantId}/available-tables")
    public ResponseEntity<List<AvailableTableResponse>> getAvailableTables(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam Integer guestCount) {
        List<AvailableTableResponse> availableTables = restaurantService.getAvailableTables(restaurantId, date,
                guestCount);
        return ResponseEntity.ok(availableTables);
    }

}