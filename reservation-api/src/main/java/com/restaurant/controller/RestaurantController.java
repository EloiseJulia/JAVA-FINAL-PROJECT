package com.restaurant.controller;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.request.CreateTableRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    
    private final RestaurantService restaurantService;
    
    public RestaurantController(@NonNull RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }
    
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody @NonNull CreateRestaurantRequest request) {
        RestaurantResponse response = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurant(@PathVariable @NonNull Long id) {
        RestaurantResponse response = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> responses = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(responses);
    }
    
    @PostMapping("/{restaurantId}/tables")
    public ResponseEntity<TableResponse> addTableToRestaurant(
            @PathVariable @NonNull Long restaurantId,
            @Valid @RequestBody @NonNull CreateTableRequest request) {
        
        // Ensure restaurantId in path matches request
        if (!restaurantId.equals(request.getRestaurantId())) {
            request.setRestaurantId(restaurantId);
        }
        
        TableResponse response = restaurantService.addTableToRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{restaurantId}/tables")
    public ResponseEntity<List<TableResponse>> getRestaurantTables(
            @PathVariable @NonNull Long restaurantId) {
        List<TableResponse> responses = restaurantService.getRestaurantTables(restaurantId);
        return ResponseEntity.ok(responses);
    }
}