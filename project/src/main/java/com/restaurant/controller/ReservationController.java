package com.restaurant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

import com.restaurant.service.ReservationService;
import com.restaurant.model.Reservation;
import com.restaurant.dto.request.ReservationRequest;
import com.restaurant.dto.response.ReservationResponse;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @PostMapping
    public ReservationResponse createReservation(@RequestBody CreateReservationRequest request) {
        Reservation r = reservationService.createReservation(
            request.getCustomerId(),
            request.getTableId(),
            request.getReservationTime(),
            request.getGuests()
        );
        return toResponse(r);
    }

    @PostMapping("/{id}/cancel")
    public ReservationResponse cancelReservation(@PathVariable Long id) {
        return toResponse(reservationService.cancelReservation(id));
    }

    @PostMapping("/{id}/confirm")
    public ReservationResponse confirmReservation(@PathVariable Long id) {
        return toResponse(reservationService.confirmReservation(id));
    }

    @PostMapping("/{id}/complete")
    public ReservationResponse completeReservation(@PathVariable Long id) {
        return toResponse(reservationService.completeReservation(id));
    }

    @GetMapping("/customer/{customerId}")
    public List<ReservationResponse> getByCustomer(@PathVariable Long customerId) {
        return reservationService.getReservationsByCustomer(customerId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private ReservationResponse toResponse(Reservation r) {
        ReservationResponse resp = new ReservationResponse();
        resp.setId(r.getId());
        resp.setCustomerId(r.getCustomer().getId());
        resp.setTableId(r.getTable().getId());
        resp.setReservationTime(r.getReservationTime());
        resp.setGuests(r.getGuests());
        resp.setStatus(r.getStatus());
        return resp;
    }
}
