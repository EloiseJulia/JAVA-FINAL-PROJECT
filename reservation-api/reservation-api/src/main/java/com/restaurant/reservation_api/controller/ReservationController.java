package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.request.UpdateReservationStatusRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse response = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{reservationId}")
    public ReservationResponse getReservation(@PathVariable Long reservationId) {
        return reservationService.getReservation(reservationId);
    }

    @GetMapping
    public List<ReservationResponse> searchReservations(@RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) ReservationStatus status) {
        return reservationService.searchReservations(restaurantId, date, status);
    }

    @PatchMapping("/{reservationId}/status")
    public ReservationResponse updateStatus(@PathVariable Long reservationId,
            @Valid @RequestBody UpdateReservationStatusRequest request) {
        return reservationService.updateStatus(reservationId, request);
    }

    @PostMapping("/{reservationId}/cancel")
    public ReservationResponse cancelReservation(@PathVariable Long reservationId) {
        return reservationService.cancelReservation(reservationId);
    }
}
