package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.service.RestaurantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/restaurants") //Define base URL
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // GET http://localhost:8080/api/restaurants
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        
        List<RestaurantResponse> response = restaurants.stream()
                .map(RestaurantResponse::new)
                .collect(Collectors.toList());//((Clean Code requires that entities not be exposed))
        
        return ResponseEntity.ok(response);
    }

    // GET http://localhost:8080/api/restaurants/1
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        Restaurant restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(new RestaurantResponse(restaurant));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<Map<String, Object>> checkAvailability(
            @PathVariable Long id,
            @RequestParam LocalDateTime dateTime) { 
        
        Map<String, Object> availability = restaurantService.checkAvailability(id, dateTime);
        return ResponseEntity.ok(availability);
    }
}