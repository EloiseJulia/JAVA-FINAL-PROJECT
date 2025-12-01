package com.restaurant.controller;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.dto.response.ReservationResponseMapper;
import com.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ReservationResponse create(
            @Valid @RequestBody CreateReservationRequest request
    ) {
        return ReservationResponseMapper.toResponse(
                reservationService.createReservation(
                        request.restaurantId(),
                        request.tableId(),
                        request.customerId(),
                        request.reservationDate(),
                        request.startTime(),
                        request.guestCount()
                )
        );
    }

    @GetMapping("/{id}")
    public ReservationResponse getById(@PathVariable Long id) {
        return ReservationResponseMapper.toResponse(reservationService.getById(id));
    }

    @PostMapping("/{id}/cancel")
    public ReservationResponse cancel(@PathVariable Long id) {
        return ReservationResponseMapper.toResponse(reservationService.cancel(id));
    }
}



