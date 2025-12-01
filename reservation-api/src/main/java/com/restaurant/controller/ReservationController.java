package com.restaurant.controller;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.entity.Reservation;
import com.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;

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
        Reservation reservation = reservationService.createReservation(
                request.getRestaurantId(),
                request.getTableId(),
                request.getCustomerId(),
                LocalDate.parse(request.getReservationDate()),
                LocalTime.parse(request.getStartTime()),
                request.getGuestCount()
        );
        return toResponse(reservation);
    }

    @GetMapping("/{id}")
    public ReservationResponse getById(@PathVariable Long id) {
        return toResponse(reservationService.getById(id));
    }

    @PostMapping("/{id}/cancel")
    public ReservationResponse cancel(@PathVariable Long id) {
        return toResponse(reservationService.cancel(id));
    }

    private ReservationResponse toResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setRestaurantId(reservation.getRestaurant().getId());
        response.setTableId(reservation.getTable().getId());
        response.setCustomerId(reservation.getCustomer().getId());
        response.setReservationDate(reservation.getReservationDate().toString());
        response.setStartTime(reservation.getStartTime().toString());
        response.setGuestCount(reservation.getGuestCount());
        response.setStatus(reservation.getStatus().name());
        return response;
    }
}



