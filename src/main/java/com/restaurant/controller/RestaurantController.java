package com.restaurant.controller;

import com.restaurant.dto.request.RestaurantRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.model.RestaurantTable;
import com.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        RestaurantResponse restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(restaurant);
    }

    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody RestaurantRequest request) {
        RestaurantResponse created = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}/tables")
    public ResponseEntity<List<RestaurantTable>> getRestaurantTables(@PathVariable Long id) {
        List<RestaurantTable> tables = restaurantService.getRestaurantTables(id);
        return ResponseEntity.ok(tables);
    }

    @PostMapping("/{id}/tables")
    public ResponseEntity<RestaurantTable> addTableToRestaurant(
            @PathVariable Long id,
            @RequestParam String tableNumber,
            @RequestParam Integer capacity,
            @RequestParam(required = false) String description) {

        RestaurantTable table = restaurantService.addTableToRestaurant(id, tableNumber, capacity, description);
        return ResponseEntity.status(HttpStatus.CREATED).body(table);
    }
}