package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.service.RestaurantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing restaurant operations.
 * Provides REST endpoints for restaurant CRUD operations and table management.
 */
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    /**
     * Create a new restaurant.
     * 
     * @param restaurant the restaurant object containing name, address, phone
     *                   number, and description
     * @return the created restaurant response with HTTP 201 Created status
     */
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@RequestBody Restaurant restaurant) {
        RestaurantResponse response = restaurantService.createRestaurant(restaurant);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieve a restaurant by ID.
     * 
     * @param id the restaurant ID
     * @return the restaurant response if found, or HTTP 404 Not Found if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        return restaurantService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Search restaurants by name (case-insensitive partial match).
     * 
     * @param name the name to search for
     * @return a list of matching restaurant responses
     */
    @GetMapping("/search")
    public ResponseEntity<List<RestaurantResponse>> searchRestaurantsByName(@RequestParam String name) {
        List<RestaurantResponse> results = restaurantService.searchByName(name);
        return ResponseEntity.ok(results);
    }

    /**
     * List all tables for a specific restaurant.
     * 
     * @param restaurantId the restaurant ID
     * @return a list of table information for the restaurant
     */
    @GetMapping("/{restaurantId}/tables")
    public ResponseEntity<List<RestaurantResponse.TableInfo>> listRestaurantTables(@PathVariable Long restaurantId) {
        List<RestaurantResponse.TableInfo> tables = restaurantService.listTables(restaurantId);
        return ResponseEntity.ok(tables);
    }

    /**
     * Add a new table to a restaurant.
     * 
     * @param restaurantId the restaurant ID
     * @param table        the table object containing table number and capacity
     * @return the created table information with HTTP 201 Created status
     */
    @PostMapping("/{restaurantId}/tables")
    public ResponseEntity<RestaurantResponse.TableInfo> addTableToRestaurant(@PathVariable Long restaurantId,
            @RequestBody RestaurantTable table) {
        RestaurantResponse.TableInfo tableInfo = restaurantService.addTable(restaurantId, table);
        return ResponseEntity.status(HttpStatus.CREATED).body(tableInfo);
    }

    /**
     * Delete a restaurant by ID.
     * 
     * @param id the restaurant ID to delete
     * @return HTTP 204 No Content on success
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {
        restaurantService.deleteRestaurant(id);
        return ResponseEntity.noContent().build();
    }
}
