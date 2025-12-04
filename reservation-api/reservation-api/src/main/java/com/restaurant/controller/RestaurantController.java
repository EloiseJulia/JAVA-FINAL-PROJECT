package com.restaurant.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.restaurant.dto.request.*;
import com.restaurant.dto.response.*;
import com.restaurant.model.Reservation;
import com.restaurant.model.restaurant.Restaurant;
import com.restaurant.service.ReservationService;
import com.restaurant.service.RestaurantService;

@RestController
@RequestMapping("/api")
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private ReservationService reservationService;

    @GetMapping("/restaurants")
    public ResponseEntity<List<Restaurant>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/restaurants/{id}")
    public ResponseEntity<Restaurant> getRestaurantById(@PathVariable Long id) {
        Restaurant restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(restaurant);
    }

    @GetMapping("/restaurants/{id}/availability")
    public ResponseEntity<AvailabilityResponse> checkAvailability(
            @PathVariable Long id,
            @RequestParam String date,
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam Integer guests) {
        AvailabilityRequest request = new AvailabilityRequest();
        AvailabilityResponse response = restaurantService.checkAvailability(id, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reservations")
    public ResponseEntity<?> createReservation(@RequestBody CreateReservationRequest request) {
        try {
            Reservation reservation = reservationService.createReservation(request);
            return ResponseEntity.ok(new ReservationResponse(reservation));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/reservations/{id}")
    public ResponseEntity<?> getReservation(@PathVariable Long id) {
        try {
            Reservation reservation = reservationService.getReservationById(id);
            return ResponseEntity.ok(new ReservationResponse(reservation));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/reservations")
    public ResponseEntity<List<Reservation>> getReservationsByCustomer(
            @RequestParam(required = false) Long customerId) {
        if (customerId != null) {
            List<Reservation> reservations = reservationService.getReservationsByCustomerId(customerId);
            return ResponseEntity.ok(reservations);
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/reservations/{id}/cancel")
    public ResponseEntity<?> cancelReservation(@PathVariable Long id) {
        try {
            Reservation reservation = reservationService.cancelReservation(id);
            return ResponseEntity.ok(new ReservationResponse(reservation));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
