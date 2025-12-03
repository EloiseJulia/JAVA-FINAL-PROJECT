package com.restaurant.controller;

import com.restaurant.dto.AvailabilityResponse;
import com.restaurant.dto.RestaurantCreateRequest;
import com.restaurant.dto.RestaurantResponse;
import com.restaurant.dto.SuggestionResponse;
import com.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/{id}")
    public RestaurantResponse getRestaurant(@PathVariable Long id) {
        return restaurantService.getRestaurantById(id);
    }

    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody RestaurantCreateRequest request) {
        RestaurantResponse response = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/availability")
    public AvailabilityResponse getAvailability(@PathVariable Long id,
                                                @RequestParam LocalDate date) {
        return restaurantService.getAvailability(id, date);
    }

    @GetMapping("/{id}/suggestions")
    public SuggestionResponse getSuggestions(@PathVariable Long id,
                                             @RequestParam LocalDate date,
                                             @RequestParam Integer guests,
                                             @RequestParam(required = false) LocalTime time) {
        return restaurantService.getSuggestions(id, date, guests, time);
    }
}
