// controller/ReservationController.java
package com.restaurant.controller;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.request.UpdateReservationRequest;
import com.restaurant.dto.response.ApiResponse;
import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    
    private final ReservationService reservationService;
    
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<ReservationResponse>> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse response = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Reservation created successfully", response));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReservationResponse>> getReservationById(
            @PathVariable Long id) {
        ReservationResponse response = reservationService.getReservationById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getReservationsByCustomerId(
            @PathVariable Long customerId) {
        List<ReservationResponse> reservations = 
            reservationService.getReservationsByCustomerId(customerId);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }
    
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getReservationsByRestaurantId(
            @PathVariable Long restaurantId) {
        List<ReservationResponse> reservations = 
            reservationService.getReservationsByRestaurantId(restaurantId);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ReservationResponse>> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReservationRequest request) {
        ReservationResponse response = reservationService.updateReservation(id, request);
        return ResponseEntity.ok(ApiResponse.success("Reservation updated successfully", response));
    }
    
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<ReservationResponse>> cancelReservation(
            @PathVariable Long id) {
        ReservationResponse response = reservationService.cancelReservation(id);
        return ResponseEntity.ok(ApiResponse.success("Reservation cancelled successfully", response));
    }
    
    @PostMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<ReservationResponse>> confirmReservation(
            @PathVariable Long id) {
        ReservationResponse response = reservationService.confirmReservation(id);
        return ResponseEntity.ok(ApiResponse.success("Reservation confirmed successfully", response));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<ReservationResponse>> completeReservation(
            @PathVariable Long id) {
        ReservationResponse response = reservationService.completeReservation(id);
        return ResponseEntity.ok(
            ApiResponse.success("Reservation completed successfully", response)
        );
    }
        
    @GetMapping("/availability/{restaurantId}")
    public ResponseEntity<ApiResponse<AvailabilityResponse>> checkAvailability(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) 
                LocalDateTime dateTime,
            @RequestParam int partySize) {
        AvailabilityResponse response = 
            reservationService.checkAvailability(restaurantId, dateTime, partySize);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}