package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.ReservationRequest;
import com.restaurant.reservation_api.dto.ReservationResponse;
import com.restaurant.reservation_api.service.ReservationService;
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

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest request) {

        ReservationResponse response = reservationService.createReservation(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // get booking
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservation(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getReservationById(id));
    }

    // 2. cancel booking
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }

    // 3. get booking by customerid
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(@PathVariable Long customerId) {
        return ResponseEntity.ok(reservationService.getCustomerReservations(customerId));
    }
}