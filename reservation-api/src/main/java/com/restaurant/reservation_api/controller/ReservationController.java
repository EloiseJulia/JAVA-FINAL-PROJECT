package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for reservation management endpoints.
 * Handles CRUD operations and status transitions for reservations.
 * All endpoints require authentication and role-based authorization.
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * Create a new reservation.
     * Requires ADMIN or USER role. USER can only create reservations for themselves.
     * MANAGER can create reservations for their restaurant's customers.
     * 
     * @param request Reservation creation request
     * @return Created reservation details
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse response = reservationService.createReservation(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get detailed information about a specific reservation.
     * Requires ADMIN, MANAGER, or USER role.
     * USER can only view their own reservations.
     * MANAGER can only view reservations for their restaurant.
     * 
     * @param id Reservation ID
     * @return Reservation details
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    public ResponseEntity<ReservationResponse> getReservationDetails(@PathVariable Long id) {
        ReservationResponse response = reservationService.getReservationDetails(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Cancel a reservation (status: PENDING/CONFIRMED -> CANCELLED).
     * Requires ADMIN, MANAGER, or USER role.
     * USER can only cancel their own reservations.
     * MANAGER can cancel reservations for their restaurant.
     * 
     * @param id Reservation ID
     * @return Updated reservation details
     */
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id) {
        ReservationResponse response = reservationService.cancelReservation(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Confirm a reservation (status: PENDING -> CONFIRMED).
     * Requires ADMIN or MANAGER role.
     * MANAGER can only confirm reservations for their restaurant.
     * 
     * @param id Reservation ID
     * @return Updated reservation details
     */
    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ReservationResponse> confirmReservation(@PathVariable Long id) {
        ReservationResponse response = reservationService.confirmReservation(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Mark reservation as completed (status: CONFIRMED -> COMPLETED).
     * Requires ADMIN or MANAGER role.
     * MANAGER can only complete reservations for their restaurant.
     * 
     * @param id Reservation ID
     * @return Updated reservation details
     */
    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ReservationResponse> completeReservation(@PathVariable Long id) {
        ReservationResponse response = reservationService.completeReservation(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Mark reservation as no-show (status: CONFIRMED -> NO_SHOW).
     * Requires ADMIN or MANAGER role.
     * MANAGER can only mark no-show for reservations in their restaurant.
     * 
     * @param id Reservation ID
     * @return Updated reservation details
     */
    @PostMapping("/{id}/no-show")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ReservationResponse> markNoShow(@PathVariable Long id) {
        ReservationResponse response = reservationService.markNoShow(id);
        return ResponseEntity.ok(response);
    }
}