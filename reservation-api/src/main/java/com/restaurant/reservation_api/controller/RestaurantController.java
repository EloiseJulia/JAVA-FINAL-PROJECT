package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantSummaryResponse;
import com.restaurant.reservation_api.service.AvailabilityService;
import com.restaurant.reservation_api.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final AvailabilityService availabilityService;

    public RestaurantController(RestaurantService restaurantService, AvailabilityService availabilityService) {
        this.restaurantService = restaurantService;
        this.availabilityService = availabilityService;
    }

    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(
        @Valid @RequestBody CreateRestaurantRequest request
    ) {
        RestaurantResponse response = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<RestaurantSummaryResponse>> getAllRestaurants() {
        List<RestaurantSummaryResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        RestaurantResponse restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(restaurant);
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponse> getAvailability(
        @PathVariable Long id,
        @org.springframework.web.bind.annotation.RequestParam("date") LocalDate date
    ) {
        AvailabilityResponse availability = availabilityService.getAvailability(id, date);
        return ResponseEntity.ok(availability);
    }
}


