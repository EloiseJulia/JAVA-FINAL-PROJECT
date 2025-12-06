package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.UnauthorizedException;
import com.restaurant.reservation_api.model.entity.Customer;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.entity.User;
import com.restaurant.reservation_api.model.enums.Role;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.service.CustomerService;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final CustomerService customerService;
    private final ReservationRepository reservationRepository;

    public ReservationController(ReservationService reservationService,
                                 CustomerService customerService,
                                 ReservationRepository reservationRepository) {
        this.reservationService = reservationService;
        this.customerService = customerService;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Creates a new reservation.
     * Validates that the authenticated user's email matches the customer's email.
     */
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request,
            @AuthenticationPrincipal User currentUser) {
        validateCustomerOwnership(request.customerId(), currentUser);
        ReservationResponse response = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Gets a reservation by ID.
     * Validates that the authenticated user owns the reservation.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation with id " + id + " not found"));
        validateCustomerOwnership(reservation.getCustomer().getId(), currentUser);
        ReservationResponse response = reservationService.getReservationById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Cancels a reservation.
     * Validates that the authenticated user owns the reservation.
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation with id " + id + " not found"));
        validateCustomerOwnership(reservation.getCustomer().getId(), currentUser);
        ReservationResponse response = reservationService.cancelReservation(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets all reservations for a customer.
     * Validates that the authenticated user's email matches the customer's email.
     */
    @GetMapping("/customers/{customerId}")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(
            @PathVariable Long customerId,
            @AuthenticationPrincipal User currentUser) {
        validateCustomerOwnership(customerId, currentUser);
        List<ReservationResponse> reservations = reservationService.getCustomerReservations(customerId);
        return ResponseEntity.ok(reservations);
    }

    /**
     * Validates that the customer belongs to the authenticated user by comparing emails.
     * ADMIN users can access any customer's resources.
     */
    private void validateCustomerOwnership(Long customerId, User currentUser) {
        // ADMIN users can access any customer's resources
        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }
        
        Customer customer = customerService.getCustomerEntity(customerId);
        if (!customer.getEmail().equals(currentUser.getEmail())) {
            throw new UnauthorizedException("Cannot access resources for other customers");
        }
    }
}


