package com.restaurant.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.restaurant.dto.request.*;
import com.restaurant.dto.response.*;
import com.restaurant.exception.InvalidReservationException;
import com.restaurant.exception.RestaurantNotFoundException;
import com.restaurant.model.restaurant.Restaurant;
import com.restaurant.service.RestaurantService;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@RequestBody @Valid CreateRestaurantRequest request) {
        Restaurant restaurant = restaurantService.createRestaurant(request);
        RestaurantResponse response = new RestaurantResponse(restaurant);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants().stream()
                .map(RestaurantResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        Restaurant restaurant = restaurantService.getRestaurantById(id);
        RestaurantResponse response = new RestaurantResponse(restaurant);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponse> updateRestaurant(@PathVariable Long id,
            @RequestBody @Valid UpdateRestaurantRequest request) {
        Restaurant restaurant = restaurantService.updateRestaurant(id, request);
        RestaurantResponse response = new RestaurantResponse(restaurant);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {
        restaurantService.deleteRestaurant(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponse> checkAvailability(
            @PathVariable Long id,
            @RequestParam String date,
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam Integer guests) {
        AvailabilityRequest request = new AvailabilityRequest();
        request.setReservationDate(LocalDate.parse(date));
        request.setStartTime(LocalTime.parse(startTime));
        request.setEndTime(LocalTime.parse(endTime));
        request.setNumberOfGuests(guests);

        AvailabilityResponse response = restaurantService.checkAvailability(id, request);
        return ResponseEntity.ok(response);
    }
}