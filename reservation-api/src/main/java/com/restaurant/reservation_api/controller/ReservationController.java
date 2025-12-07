package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@Validated
public class ReservationController {
    
    private static final Logger logger = LoggerFactory.getLogger(ReservationController.class);
    
    private final ReservationService reservationService;
    
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }
    
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody CreateReservationRequest request) {
        logger.info("POST /api/reservations - Creating new reservation");
        ReservationResponse reservation = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        logger.info("GET /api/reservations/{} - Fetching reservation details", id);
        ReservationResponse reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(reservation);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id) {
        logger.info("DELETE /api/reservations/{} - Cancelling reservation", id);
        ReservationResponse reservation = reservationService.cancelReservation(id);
        return ResponseEntity.ok(reservation);
    }
    
    @GetMapping("/customers/{customerId}")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(@PathVariable Long customerId) {
        logger.info("GET /api/reservations/customers/{} - Fetching customer reservations", customerId);
        List<ReservationResponse> reservations = reservationService.getCustomerReservations(customerId);
        return ResponseEntity.ok(reservations);
    }
}