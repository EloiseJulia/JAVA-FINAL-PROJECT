package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantTableResponse;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody CreateRestaurantRequest request) {
        Restaurant created = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(RestaurantResponse.fromEntity(created));
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        List<RestaurantResponse> responseDtos = restaurants.stream()
                .map(RestaurantResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        Restaurant restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(RestaurantResponse.fromEntity(restaurant));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<List<RestaurantTableResponse>> checkAvailability(
            @PathVariable Long id,
            @RequestParam LocalDate date,
            @RequestParam LocalTime time) {

        var availableTables = restaurantService.getAvailableTables(id, date, time);

        List<RestaurantTableResponse> response = availableTables.stream()
                .map(RestaurantTableResponse::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }
}