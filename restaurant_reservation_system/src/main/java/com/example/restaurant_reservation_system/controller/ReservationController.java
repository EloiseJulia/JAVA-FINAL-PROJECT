package com.example.restaurant_reservation_system.controller;

import com.example.restaurant_reservation_system.dto.request.CreateReservationRequest;
import com.example.restaurant_reservation_system.dto.response.ReservationResponse;
import com.example.restaurant_reservation_system.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse createReservation(@Valid @RequestBody CreateReservationRequest request) {
        var reservation = reservationService.createReservation(
                request.customerId(),
                request.tableId(),
                request.reservationTime(),
                request.numberOfGuests()
        );
        return ReservationResponse.fromEntity(reservation);
    }

    @PatchMapping("/{id}/cancel")
    public ReservationResponse cancelReservation(@PathVariable Long id) {
        var reservation = reservationService.cancelReservation(id);
        return ReservationResponse.fromEntity(reservation);
    }

    @GetMapping("/customer/{customerId}")
    public List<ReservationResponse> getReservationsByCustomer(@PathVariable Long customerId) {
        return reservationService.getCustomerReservations(customerId).stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }
}