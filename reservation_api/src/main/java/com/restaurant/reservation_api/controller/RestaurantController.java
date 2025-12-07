package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.model.dto.RestaurantResponseDTO; 
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.service.RestaurantService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final com.restaurant.reservation_api.service.ReservationService reservationService;
    private static final String DEFAULT_GUEST_COUNT = "2";
    public RestaurantController(RestaurantService restaurantService, 
                                com.restaurant.reservation_api.service.ReservationService reservationService) {
        this.restaurantService = restaurantService;
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<RestaurantResponseDTO> createRestaurant(@Valid @RequestBody Restaurant restaurant) {
        Restaurant newRestaurant = restaurantService.createRestaurant(restaurant);
        return new ResponseEntity<>(new RestaurantResponseDTO(newRestaurant), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponseDTO>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        List<RestaurantResponseDTO> dtos = restaurants.stream()
                .map(RestaurantResponseDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponseDTO> getRestaurantById(@PathVariable Long id) {
        Restaurant restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(new RestaurantResponseDTO(restaurant));
    }
    
    @GetMapping("/{id}/availability")
    public ResponseEntity<com.restaurant.reservation_api.model.dto.AvailabilityResponseDTO> checkAvailability(
            @PathVariable Long id,
            @RequestParam java.time.LocalDate date,
            @RequestParam(defaultValue = DEFAULT_GUEST_COUNT) Integer guestCount) {
        
        
        java.util.List<java.time.LocalTime> slots = reservationService.findAvailableTimeSlots(id, date, guestCount);
        
        
        com.restaurant.reservation_api.model.dto.AvailabilityResponseDTO response = 
            new com.restaurant.reservation_api.model.dto.AvailabilityResponseDTO(id, date, slots);
            
        return ResponseEntity.ok(response);
    }
}