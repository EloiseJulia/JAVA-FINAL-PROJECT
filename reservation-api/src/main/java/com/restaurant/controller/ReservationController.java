package com.restaurant.controller;

import java.time.LocalDate;
import java.time.LocalTime;  // 添加import
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;  // 添加import
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.restaurant.model.dto.request.CreateReservationRequest;
import com.restaurant.model.dto.response.AvailabilityResponse;
import com.restaurant.model.dto.response.ReservationResponse;
import com.restaurant.service.ReservationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody CreateReservationRequest request) {  // 添加@Valid
        return ResponseEntity.status(201).body(reservationService.createReservation(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservation(@PathVariable Long id, @RequestParam Long customerId) {
        return ResponseEntity.ok(reservationService.getReservationById(id, customerId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id, @RequestParam Long customerId) {
        return ResponseEntity.ok(reservationService.cancelReservation(id, customerId));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(@PathVariable Long customerId) {
        return ResponseEntity.ok(reservationService.getCustomerReservations(customerId));
    }

    @GetMapping("/restaurant/{restaurantId}/availability")  // 修复：返回AvailabilityResponse
    public ResponseEntity<AvailabilityResponse> checkAvailability(@PathVariable Long restaurantId,
                                                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime) {
        return ResponseEntity.ok(reservationService.checkAvailability(restaurantId, date, startTime));
    }
}