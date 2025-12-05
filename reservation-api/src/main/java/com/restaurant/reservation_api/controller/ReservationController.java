package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Reservation management endpoints")
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESTAURANT_OWNER')")
    @Operation(summary = "Get all reservations", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {

        return ResponseEntity.ok(List.of());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Create a new reservation", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse response = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/auto-assign")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Create reservation with auto table assignment", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<ReservationResponse> createReservationWithAutoAssignment(
            @Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse response = reservationService.createReservationWithAutoAssignment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESTAURANT_OWNER') or " +
            "(hasRole('CUSTOMER') and @reservationSecurityService.isCustomerReservation(#id, authentication.principal.customer.id))")
    @Operation(summary = "Get reservation by ID", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<ReservationResponse> getReservation(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping("/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get current customer reservations", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<List<ReservationResponse>> getCurrentCustomerReservations(
            @AuthenticationPrincipal com.restaurant.reservation_api.model.User user) {
        Long customerId = user.getCustomer().getId();
        List<ReservationResponse> reservations = reservationService.getCustomerReservations(customerId);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and #customerId == authentication.principal.customer.id)")
    @Operation(summary = "Get customer reservations", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(
            @PathVariable Long customerId) {
        List<ReservationResponse> reservations = reservationService.getCustomerReservations(customerId);
        return ResponseEntity.ok(reservations);
    }

    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESTAURANT_OWNER')")
    @Operation(summary = "Confirm reservation", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<ReservationResponse> confirmReservation(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.confirmReservation(id);
        return ResponseEntity.ok(reservation);
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESTAURANT_OWNER') or " +
            "(hasRole('CUSTOMER') and @reservationSecurityService.isCustomerReservation(#id, authentication.principal.customer.id))")
    @Operation(summary = "Cancel reservation", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.cancelReservation(id);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESTAURANT_OWNER')")
    @Operation(summary = "Get restaurant reservations for a date", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<List<ReservationResponse>> getRestaurantReservations(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<ReservationResponse> reservations = reservationService.getRestaurantReservations(restaurantId, date);
        return ResponseEntity.ok(reservations);
    }
}