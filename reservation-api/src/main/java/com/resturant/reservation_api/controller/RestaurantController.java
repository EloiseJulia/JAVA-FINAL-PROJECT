package com.resturant.reservation_api.controller;

import com.resturant.reservation_api.dto.request.CreateRestaurantRequest;
import com.resturant.reservation_api.dto.request.UpdateRestaurantRequest;
import com.resturant.reservation_api.dto.response.RestaurantResponse;
import com.resturant.reservation_api.dto.response.RestaurantSummary;
import com.resturant.reservation_api.dto.response.TableResponse;
import com.resturant.reservation_api.service.RestaurantService;
import com.resturant.reservation_api.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final TableService tableService;

    public RestaurantController(RestaurantService restaurantService,
                                TableService tableService) {
        this.restaurantService = restaurantService;
        this.tableService = tableService;
    }

    /**
     * Get all restaurants
     */
    @GetMapping
    public ResponseEntity<List<RestaurantSummary>> getAllRestaurants() {
        List<RestaurantSummary> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    /**
     * Get restaurant details by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        RestaurantResponse restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(restaurant);
    }

    /**
     * Create restaurant
     */
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse restaurant = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurant);
    }

    /**
     * Update restaurant
     */
    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponse> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRestaurantRequest request) {
        RestaurantResponse restaurant = restaurantService.updateRestaurant(id, request);
        return ResponseEntity.ok(restaurant);
    }

    /**
     * Delete restaurant
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {
        restaurantService.deleteRestaurant(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Search restaurants
     */
    @GetMapping("/search")
    public ResponseEntity<List<RestaurantSummary>> searchRestaurants(
            @RequestParam String name) {
        List<RestaurantSummary> restaurants = restaurantService.searchRestaurants(name);
        return ResponseEntity.ok(restaurants);
    }

    /**
     * Get all tables for restaurant
     */
    @GetMapping("/{id}/tables")
    public ResponseEntity<List<TableResponse>> getRestaurantTables(@PathVariable Long id) {
        List<TableResponse> tables = tableService.getRestaurantTables(id);
        return ResponseEntity.ok(tables);
    }
}
