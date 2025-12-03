package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles all restaurant-related endpoints
 */
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    @Autowired
    private final RestaurantService restaurantService;

    @Autowired
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // GET /api/restaurants → List all restaurants
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        return ResponseEntity.ok(restaurantService.getAllRestaurants());
    }

    // GET /api/restaurants/{id} → Restaurant details including its tables
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    // GET /api/restaurants/{id}/tables → Only tables of a specific restaurant
    @GetMapping("/{id}/tables")
    public ResponseEntity<List<TableResponse>> getTablesByRestaurant(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getTablesByRestaurant(id));
    }
}
