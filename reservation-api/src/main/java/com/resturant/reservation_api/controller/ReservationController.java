package com.resturant.reservation_api.controller;

import com.resturant.reservation_api.dto.request.CreateReservationRequest;
import com.resturant.reservation_api.dto.request.UpdateReservationRequest;
import com.resturant.reservation_api.dto.response.ReservationResponse;
import com.resturant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * Get all reservations
     */
    @GetMapping
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        List<ReservationResponse> reservations = reservationService.getAllReservations();
        return ResponseEntity.ok(reservations);
    }

    /**
     * Get reservation details by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * Create reservation
     */
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse reservation = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }

    /**
     * Update reservation
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReservationRequest request) {
        ReservationResponse reservation = reservationService.updateReservation(id, request);
        return ResponseEntity.ok(reservation);
    }

    /**
     * Cancel reservation
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Confirm reservation
     */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<ReservationResponse> confirmReservation(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.confirmReservation(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * Complete reservation
     */
    @PutMapping("/{id}/complete")
    public ResponseEntity<ReservationResponse> completeReservation(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.completeReservation(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * Mark as no-show
     */
    @PutMapping("/{id}/no-show")
    public ResponseEntity<ReservationResponse> markAsNoShow(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.markAsNoShow(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * Get all restaurant reservations
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<ReservationResponse>> getRestaurantReservations(
            @PathVariable Long restaurantId) {
        List<ReservationResponse> reservations = reservationService.getRestaurantReservations(restaurantId);
        return ResponseEntity.ok(reservations);
    }
}
