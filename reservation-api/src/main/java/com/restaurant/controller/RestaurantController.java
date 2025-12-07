package com.restaurant.controller;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.request.CreateTableRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.RestaurantResponse.TableResponse;
import com.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    
    private final RestaurantService restaurantService;
    
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }
    
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse restaurant = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurant);
    }
    
    @PostMapping("/{id}/tables")
    public ResponseEntity<TableResponse> createTable(
            @PathVariable Long id,
            @Valid @RequestBody CreateTableRequest request) {
        TableResponse table = restaurantService.createTable(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(table);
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
    
    @GetMapping("/{id}/tables")
    public ResponseEntity<List<TableResponse>> getRestaurantTables(@PathVariable Long id) {
        List<TableResponse> tables = restaurantService.getRestaurantTables(id);
        return ResponseEntity.ok(tables);
    }
    
    @GetMapping("/{id}/availability")
    public ResponseEntity<List<String>> checkAvailability(
            @PathVariable Long id,
            @RequestParam LocalDate date) {
        List<String> availableTimeSlots = restaurantService.checkAvailability(id, date);
        return ResponseEntity.ok(availableTimeSlots);
    }
}

