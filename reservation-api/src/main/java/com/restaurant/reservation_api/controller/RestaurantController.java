package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.RestaurantRequest;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for restaurant operations
 * Handles all HTTP requests related to restaurants
 */
@RestController
@RequestMapping("/api/restaurants")
@CrossOrigin(origins = "*", maxAge = 3600)
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    /**
     * Get all restaurants
     * 
     * @return list of all restaurants
     */
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        List<RestaurantResponse> responses = restaurants.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Get a specific restaurant by ID
     * 
     * @param id the restaurant ID
     * @return the restaurant if found
     */
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        Restaurant restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(convertToResponse(restaurant));
    }

    /**
     * Create a new restaurant
     * 
     * @param request the restaurant creation request
     * @return the created restaurant
     */
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody RestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setOpeningTime(LocalTime.parse(request.getOpeningTime()));
        restaurant.setClosingTime(LocalTime.parse(request.getClosingTime()));

        Restaurant createdRestaurant = restaurantService.createRestaurant(restaurant);
        return new ResponseEntity<>(convertToResponse(createdRestaurant), HttpStatus.CREATED);
    }

    /**
     * Update an existing restaurant
     * 
     * @param id      the restaurant ID
     * @param request the update request
     * @return the updated restaurant
     */
    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponse> updateRestaurant(@PathVariable Long id,
            @Valid @RequestBody RestaurantRequest request) {
        Restaurant restaurantDetails = new Restaurant();
        restaurantDetails.setName(request.getName());
        restaurantDetails.setAddress(request.getAddress());
        restaurantDetails.setPhoneNumber(request.getPhoneNumber());
        if (request.getOpeningTime() != null) {
            restaurantDetails.setOpeningTime(LocalTime.parse(request.getOpeningTime()));
        }
        if (request.getClosingTime() != null) {
            restaurantDetails.setClosingTime(LocalTime.parse(request.getClosingTime()));
        }

        Restaurant updatedRestaurant = restaurantService.updateRestaurant(id, restaurantDetails);
        return ResponseEntity.ok(convertToResponse(updatedRestaurant));
    }

    /**
     * Delete a restaurant
     * 
     * @param id the restaurant ID
     * @return no content response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {
        restaurantService.deleteRestaurant(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Convert Restaurant entity to RestaurantResponse DTO
     */
    private RestaurantResponse convertToResponse(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhoneNumber(restaurant.getPhoneNumber());
        response.setOpeningTime(restaurant.getOpeningTime());
        response.setClosingTime(restaurant.getClosingTime());
        return response;
    }
}
