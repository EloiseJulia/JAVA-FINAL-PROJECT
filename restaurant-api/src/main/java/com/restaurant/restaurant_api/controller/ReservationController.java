package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.request.reservation.CreateReservationRequest;
import com.restaurant.restaurant_api.dto.request.reservation.ReservationQueryRequest;
import com.restaurant.restaurant_api.dto.request.reservation.UpdateReservationRequest;
import com.restaurant.restaurant_api.dto.response.reservation.ReservationResponse;
import com.restaurant.restaurant_api.dto.response.reservation.ReservationSummaryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for reservation management operations
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @GetMapping
    public ResponseEntity<List<ReservationSummaryResponse>> getAllReservations() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReservationSummaryResponse>> getCustomerReservations(
            @PathVariable Long customerId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/my-reservations")
    public ResponseEntity<List<ReservationSummaryResponse>> getMyReservations() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(
            @PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReservationRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(
            @PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/search")
    public ResponseEntity<List<ReservationSummaryResponse>> searchReservations(
            @Valid @RequestBody ReservationQueryRequest queryRequest) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}