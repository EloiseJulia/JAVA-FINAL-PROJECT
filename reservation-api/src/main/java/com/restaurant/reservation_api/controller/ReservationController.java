package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.service.ReservationService;
import com.restaurant.reservation_api.repository.CustomerRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing reservation operations.
 * Provides REST endpoints for creating, retrieving, and managing reservations.
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final CustomerRepository customerRepository;

    public ReservationController(ReservationService reservationService, CustomerRepository customerRepository) {
        this.reservationService = reservationService;
        this.customerRepository = customerRepository;
    }

    /**
     * Create a new reservation.
     * 
     * @param request the reservation creation request containing customer ID,
     *                restaurant ID, time window, and guest count
     * @return the created reservation response with HTTP 201 Created status
     * @throws ResourceNotFoundException    if customer or restaurant not found
     * @throws ValidationException          if reservation duration is less than 30
     *                                      minutes
     * @throws ReservationConflictException if no available tables for the requested
     *                                      time and guest count
     */
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(HttpServletRequest servletRequest,
            @RequestBody CreateReservationRequest request) {
        // Ensure the user is authenticated via JwtFilter
        Object emailAttr = servletRequest.getAttribute("userEmail");
        if (emailAttr == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = emailAttr.toString();
        // Map authenticated user email to a Customer and override customerId for safety
        var customerOpt = customerRepository.findByEmail(email);
        if (customerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        request.setCustomerId(customerOpt.get().getId());

        ReservationResponse response = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Find all reservations for a specific customer.
     * 
     * @param customerId the customer ID
     * @return a list of reservation responses for the customer
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReservationResponse>> getReservationsByCustomer(@PathVariable Long customerId) {
        List<ReservationResponse> reservations = reservationService.findByCustomer(customerId);
        return ResponseEntity.ok(reservations);
    }

    /**
     * Find all reservations for a specific restaurant.
     * 
     * @param restaurantId the restaurant ID
     * @return a list of reservation responses for the restaurant
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<ReservationResponse>> getReservationsByRestaurant(@PathVariable Long restaurantId) {
        List<ReservationResponse> reservations = reservationService.findByRestaurant(restaurantId);
        return ResponseEntity.ok(reservations);
    }

    /**
     * Cancel an existing reservation.
     * 
     * @param reservationId the reservation ID to cancel
     * @return the updated reservation response with cancelled status
     * @throws ResourceNotFoundException if reservation not found
     * @throws ValidationException       if reservation cannot be cancelled in its
     *                                   current state
     */
    @PutMapping("/{reservationId}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long reservationId) {
        ReservationResponse response = reservationService.cancelReservation(reservationId);
        return ResponseEntity.ok(response);
    }
}
