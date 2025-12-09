package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.service.ReservationService;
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
    public ReservationResponse cancelReservation(@PathVariable("id") Long id) {
        var reservation = reservationService.cancelReservation(id);
        return ReservationResponse.fromEntity(reservation);
    }

    @GetMapping("/customer/{customerId}")
    public List<ReservationResponse> getReservationsByCustomer(@PathVariable("customerId") Long customerId) {
        return reservationService.getCustomerReservations(customerId).stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }
}