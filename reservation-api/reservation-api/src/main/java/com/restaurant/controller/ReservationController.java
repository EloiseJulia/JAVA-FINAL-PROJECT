package com.restaurant.controller;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.InvalidReservationException;
import com.restaurant.model.Reservation;
import com.restaurant.service.ReservationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@RequestBody CreateReservationRequest request) {
        Reservation reservation = reservationService.createReservation(request);
        return ResponseEntity.ok(new ReservationResponse(reservation));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservation(@PathVariable Long id) {
        Reservation reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(new ReservationResponse(reservation));
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> getReservationsByCustomer(
            @RequestParam(required = false) Long customerId) {
        if (customerId != null) {
            List<Reservation> reservations = reservationService.getReservationsByCustomerId(customerId);
            return ResponseEntity.ok(reservations);
        }
        throw new InvalidReservationException("Customer ID is required");
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id) {
        Reservation reservation = reservationService.cancelReservation(id);
        return ResponseEntity.ok(new ReservationResponse(reservation));
    }
}