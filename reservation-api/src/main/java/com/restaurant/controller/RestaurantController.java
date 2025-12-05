package com.restaurant.controller;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.model.DiningTable;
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

    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse response = restaurantService.createRestaurant(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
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
    public ResponseEntity<List<DiningTable>> getRestaurantTables(@PathVariable Long id) { // 修复：返回List<DiningTable>
        List<DiningTable> tables = restaurantService.getRestaurantTables(id); // 修复：使用DiningTable
        return ResponseEntity.ok(tables);
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<List<DiningTable>> getAvailableTables( // 修复：返回List<DiningTable>
            @PathVariable Long id,
            @RequestParam Integer guests,
            @RequestParam String dateTime) {

        java.time.LocalDateTime reservationDateTime = java.time.LocalDateTime.parse(dateTime);
        List<DiningTable> availableTables = restaurantService.getAvailableTables(id, guests, reservationDateTime); // 修复：使用DiningTable
        return ResponseEntity.ok(availableTables);
    }
}
