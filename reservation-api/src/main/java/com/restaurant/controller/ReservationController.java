package com.restaurant.controller;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.request.CheckAvailabilityRequest;
import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    
    private final ReservationService reservationService;
    
    public ReservationController(@NonNull ReservationService reservationService) {
        this.reservationService = reservationService;
    }
    
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody @NonNull CreateReservationRequest request) {
        ReservationResponse response = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservation(@PathVariable @NonNull Long id) {
        ReservationResponse response = reservationService.getReservationById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(
            @PathVariable @NonNull Long customerId) {
        List<ReservationResponse> responses = 
            reservationService.getReservationsByCustomer(customerId);
        return ResponseEntity.ok(responses);
    }
    
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelReservation(
            @PathVariable @NonNull Long id, 
            @RequestParam(required = false) String reason) {
        reservationService.cancelReservation(id, reason);
    }
    
    @PostMapping("/availability")
    public ResponseEntity<AvailabilityResponse> checkAvailability(
            @Valid @RequestBody @NonNull CheckAvailabilityRequest request) {
        AvailabilityResponse response = reservationService.checkAvailability(request);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/confirm")
    @ResponseStatus(HttpStatus.OK)
    public void confirmReservation(@PathVariable @NonNull Long id) {
        reservationService.confirmReservation(id);
    }
    
    @PutMapping("/{id}/complete")
    @ResponseStatus(HttpStatus.OK)
    public void completeReservation(@PathVariable @NonNull Long id) {
        reservationService.completeReservation(id);
    }
}