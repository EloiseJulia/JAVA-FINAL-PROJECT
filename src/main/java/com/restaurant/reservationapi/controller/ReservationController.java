package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.service.ReservationService;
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

    // POST /api/reservations  → create reservation
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {

        ReservationResponse created = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/reservations/{id}  → get one reservation
    @GetMapping("/{id}")
    public ReservationResponse getReservation(@PathVariable Long id) {
        return reservationService.getReservation(id);
    }

    // GET /api/reservations/customer/{customerId}  → customer history
    @GetMapping("/customer/{customerId}")
    public List<ReservationResponse> getCustomerReservations(@PathVariable Long customerId) {
        return reservationService.getReservationsForCustomer(customerId);
    }

    // POST /api/reservations/{id}/cancel  → cancel reservation
    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }
}
