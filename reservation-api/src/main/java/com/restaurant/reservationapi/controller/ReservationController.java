package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.ReservationRequestDTO;
import com.restaurant.reservationapi.dto.response.ReservationResponseDTO;
import com.restaurant.reservationapi.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO createReservation(@Valid @RequestBody ReservationRequestDTO request) {
        return reservationService.createReservation(request);
    }

    @GetMapping("/{id}")
    public ReservationResponseDTO getReservation(@PathVariable Long id) {
        return reservationService.getReservation(id);
    }

    @PatchMapping("/{id}/cancel")
    public ReservationResponseDTO cancelReservation(@PathVariable Long id) {
        return reservationService.cancelReservation(id);
    }
}
