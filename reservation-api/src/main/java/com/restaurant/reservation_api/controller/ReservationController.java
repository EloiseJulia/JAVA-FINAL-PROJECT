package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationSummaryResponse;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationSummaryResponse> createReservation(
        @Valid @RequestBody CreateReservationRequest request
    ) {
        var reservation = reservationService.createReservation(request);
        var response = convertToSummary(reservation);
        return ResponseEntity.status(201).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationSummaryResponse> getReservation(
        @PathVariable Long id
    ) {
        var reservation = reservationService.getReservationById(id);
        var response = convertToSummary(reservation);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ReservationSummaryResponse> cancelReservation(
        @PathVariable Long id
    ) {
        var reservation = reservationService.cancelReservation(id);
        var response = convertToSummary(reservation);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReservationSummaryResponse>> getCustomerReservations(
        @PathVariable Long customerId
    ) {
        List<ReservationSummaryResponse> response = reservationService.getCustomerReservations(customerId);
        return ResponseEntity.ok(response);
    }

    private ReservationSummaryResponse convertToSummary(
        com.restaurant.reservation_api.model.Reservation reservation
    ) {
        ReservationSummaryResponse response = new ReservationSummaryResponse();
        response.setId(reservation.getId());
        response.setReservationCode(reservation.getReservationCode());
        response.setRestaurantName(reservation.getRestaurant().getName());
        response.setTableNumber(reservation.getTable().getTableNumber());
        response.setDate(reservation.getDate());
        
        String timeSlot = reservation.getTimeSlot().getStartTime() + " - " + 
                         reservation.getTimeSlot().getDurationMinutes() + " mins";
        response.setTimeSlot(timeSlot);
        
        response.setNumberOfGuests(reservation.getNumberOfGuests());
        response.setStatus(reservation.getStatus());
        return response;
    }
}