package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantOpeningHours;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.service.RestaurantService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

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
     * Get all restaurants.
     * 
     * @return a list of all restaurant responses
     */
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.findAll();
        return ResponseEntity.ok(restaurants);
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

    /**
     * Add opening hours to a restaurant.
     * 
     * @param restaurantId the restaurant ID
     * @param openingHours the opening hours object containing day, open time, and
     *                     close time
     * @return the created opening hours information with HTTP 201 Created status
     */
    @PostMapping("/{restaurantId}/opening-hours")
    public ResponseEntity<RestaurantResponse.OpeningHoursInfo> addOpeningHours(
            @PathVariable Long restaurantId,
            @RequestBody RestaurantOpeningHours openingHours) {
        RestaurantResponse.OpeningHoursInfo info = restaurantService.addOpeningHours(restaurantId, openingHours);
        return ResponseEntity.status(HttpStatus.CREATED).body(info);
    }

    /**
     * List all opening hours for a restaurant.
     * 
     * @param restaurantId the restaurant ID
     * @return a list of opening hours for the restaurant
     */
    @GetMapping("/{restaurantId}/opening-hours")
    public ResponseEntity<List<RestaurantResponse.OpeningHoursInfo>> listOpeningHours(@PathVariable Long restaurantId) {
        List<RestaurantResponse.OpeningHoursInfo> hours = restaurantService.listOpeningHours(restaurantId);
        return ResponseEntity.ok(hours);
    }

    /**
     * Get availability for a restaurant on a specific date.
     * 
     * @param restaurantId    the restaurant ID
     * @param date            the date to check availability for (format:
     *                        yyyy-MM-dd)
     * @param numberOfGuests  optional number of guests (default: 2)
     * @param durationMinutes optional duration in minutes (default: 120)
     * @return availability information with available time slots
     */
    @GetMapping("/{restaurantId}/availability")
    public ResponseEntity<AvailabilityResponse> getAvailability(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false, defaultValue = "2") Integer numberOfGuests,
            @RequestParam(required = false, defaultValue = "120") Integer durationMinutes) {
        AvailabilityResponse availability = restaurantService.getAvailability(
                restaurantId, date, numberOfGuests, durationMinutes);
        return ResponseEntity.ok(availability);
    }
}
