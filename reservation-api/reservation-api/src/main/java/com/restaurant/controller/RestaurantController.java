package com.restaurant.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.restaurant.dto.request.*;
import com.restaurant.dto.response.*;
import com.restaurant.model.Reservation;
import com.restaurant.model.restaurant.Restaurant;
import com.restaurant.service.ReservationService;
import com.restaurant.service.RestaurantService;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private ReservationService reservationService;

    @PostMapping
    public ResponseEntity<?> createRestaurant(@RequestBody CreateRestaurantRequest request) {
        try {
            Restaurant restaurant = restaurantService.createRestaurant(request);
            RestaurantResponse response = new RestaurantResponse(restaurant);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Restaurant>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRestaurantById(@PathVariable Long id) {
        try {
            Restaurant restaurant = restaurantService.getRestaurantById(id);
            RestaurantResponse response = new RestaurantResponse(restaurant);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRestaurant(@PathVariable Long id, @RequestBody UpdateRestaurantRequest request) {
        try {
            Restaurant restaurant = restaurantService.updateRestaurant(id, request);
            RestaurantResponse response = new RestaurantResponse(restaurant);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRestaurant(@PathVariable Long id) {
        try {
            restaurantService.deleteRestaurant(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<?> checkAvailability(
            @PathVariable Long id,
            @RequestParam String date,
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam Integer guests) {
        try {
            AvailabilityRequest request = new AvailabilityRequest();
            request.setReservationDate(LocalDate.parse(date));
            request.setStartTime(LocalTime.parse(startTime));
            request.setEndTime(LocalTime.parse(endTime));
            request.setNumberOfGuests(guests);

            AvailabilityResponse response = restaurantService.checkAvailability(id, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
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