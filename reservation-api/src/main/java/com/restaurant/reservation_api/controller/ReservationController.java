package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.ReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for reservation operations
 * Handles all HTTP requests related to reservations
 */
@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    /**
     * Get all reservations
     * 
     * @return list of all reservations
     */
    @GetMapping
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        List<Reservation> reservations = reservationService.getAllReservations();
        List<ReservationResponse> responses = reservations.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Get a specific reservation by ID
     * 
     * @param id the reservation ID
     * @return the reservation if found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        Reservation reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(convertToResponse(reservation));
    }

    /**
     * Get all reservations for a specific customer
     * 
     * @param customerId the customer ID
     * @return list of customer's reservations
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReservationResponse>> getReservationsByCustomerId(
            @PathVariable Long customerId) {
        List<Reservation> reservations = reservationService.getReservationsByCustomerId(customerId);
        List<ReservationResponse> responses = reservations.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Create a new reservation
     * 
     * Validates:
     * - Reservation is not in the past
     * - Guest count does not exceed table capacity
     * - Reservation time is within restaurant operating hours
     * - No double-booking at the requested time
     * 
     * @param request the reservation creation request
     * @return the created reservation
     */
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest request) {
        Reservation reservation = new Reservation();
        reservation.setReservationDateTime(request.getReservationDateTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());

        Reservation customer = new Reservation();
        customer.setId(request.getCustomerId());
        reservation.setCustomer(new com.restaurant.reservation_api.model.Customer());
        reservation.getCustomer().setId(request.getCustomerId());

        Reservation table = new Reservation();
        table.setId(request.getTableId());
        reservation.setTable(new com.restaurant.reservation_api.model.Table());
        reservation.getTable().setId(request.getTableId());

        Reservation createdReservation = reservationService.createReservation(reservation);
        return new ResponseEntity<>(convertToResponse(createdReservation), HttpStatus.CREATED);
    }

    /**
     * Update a reservation (change number of guests or status)
     * 
     * @param id      the reservation ID
     * @param request the update request
     * @return the updated reservation
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(@PathVariable Long id,
            @Valid @RequestBody ReservationRequest request) {
        Reservation reservationDetails = new Reservation();
        reservationDetails.setNumberOfGuests(request.getNumberOfGuests());

        Reservation updatedReservation = reservationService.updateReservation(id, reservationDetails);
        return ResponseEntity.ok(convertToResponse(updatedReservation));
    }

    /**
     * Cancel a reservation
     * Only PENDING and CONFIRMED reservations can be cancelled
     * 
     * @param id the reservation ID
     * @return the cancelled reservation
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id) {
        Reservation cancelledReservation = reservationService.cancelReservation(id);
        return ResponseEntity.ok(convertToResponse(cancelledReservation));
    }

    /**
     * Convert Reservation entity to ReservationResponse DTO
     */
    private ReservationResponse convertToResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationDateTime(reservation.getReservationDateTime());
        response.setNumberOfGuests(reservation.getNumberOfGuests());
        response.setStatus(reservation.getStatus());
        response.setCustomerId(reservation.getCustomer().getId());
        response.setTableId(reservation.getTable().getId());
        response.setCreatedAt(reservation.getCreatedAt());
        response.setUpdatedAt(reservation.getUpdatedAt());
        return response;
    }
}
