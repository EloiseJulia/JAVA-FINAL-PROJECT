package com.restaurant.controller;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.request.UpdateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.InvalidReservationException;
import com.restaurant.model.Reservation;
import com.restaurant.service.ReservationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@RequestBody @Valid CreateReservationRequest request) {
        Reservation reservation = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ReservationResponse(reservation));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservation(@PathVariable Long id) {
        Reservation reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(new ReservationResponse(reservation));
    }

    @GetMapping
    public ResponseEntity<List<ReservationResponse>> getReservationsByCustomer(
            @RequestParam(required = false) Long customerId) {
        if (customerId != null) {
            List<Reservation> reservations = reservationService.getReservationsByCustomerId(customerId);
            List<ReservationResponse> responses = reservations.stream()
                    .map(ReservationResponse::new)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responses);
        }
        throw new InvalidReservationException("Customer ID is required");
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id) {
        Reservation reservation = reservationService.cancelReservation(id);
        return ResponseEntity.ok(new ReservationResponse(reservation));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(@PathVariable Long id,
            @RequestBody @Valid UpdateReservationRequest request) {
        Reservation reservation = reservationService.updateReservation(id, request);
        return ResponseEntity.ok(new ReservationResponse(reservation));
    }
}