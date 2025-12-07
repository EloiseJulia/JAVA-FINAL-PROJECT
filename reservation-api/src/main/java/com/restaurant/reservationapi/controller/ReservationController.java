package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservation Management", description = "APIs for managing restaurant table reservations")
public class ReservationController {

    private final ReservationService reservationService;

    @Operation(summary = "Create a reservation", description = "Create a new table reservation")
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse response = reservationService
                .createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update reservation", description = "Update an existing reservation's details")
    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse response = reservationService
                .updateReservation(id, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get reservation by ID", description = "Retrieve a specific reservation by its ID")
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(
            @PathVariable Long id) {
        ReservationResponse response = reservationService
                .getReservationById(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Cancel reservation", description = "Cancel an existing reservation")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get customer reservations", description = "Retrieve all reservations for a specific customer")
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(
            @PathVariable Long customerId) {
        List<ReservationResponse> reservations = reservationService
                .getCustomerReservations(customerId);
        return ResponseEntity.ok(reservations);
    }

    @Operation(summary = "Complete reservation", description = "Mark a reservation as completed")
    @PutMapping("/{id}/complete")
    public ResponseEntity<ReservationResponse> completeReservation(@PathVariable Long id) {
        ReservationResponse response = reservationService.completeReservation(id);
        return ResponseEntity.ok(response);
    }
}
