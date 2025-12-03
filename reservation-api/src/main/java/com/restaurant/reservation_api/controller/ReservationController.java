package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody CreateReservationRequest req) {
        Reservation r = reservationService.create(req);
        return ResponseEntity.status(201).body(toResponse(r));
    }

    @GetMapping("/{id}")
    public ReservationResponse get(@PathVariable Long id) {
        return toResponse(reservationService.getById(id));
    }

    @PostMapping("/{id}/cancel")
    public ReservationResponse cancel(@PathVariable Long id) {
        return toResponse(reservationService.cancel(id));
    }

    @PostMapping("/{id}/confirm")
    public ReservationResponse confirm(@PathVariable Long id) {
        return toResponse(reservationService.confirm(id));
    }

    @PostMapping("/{id}/complete")
    public ReservationResponse complete(@PathVariable Long id) {
        return toResponse(reservationService.complete(id));
    }

    private ReservationResponse toResponse(Reservation r) {
        ReservationResponse resp = new ReservationResponse();
        resp.setId(r.getId());
        resp.setTableId(r.getTable().getId());
        resp.setCustomerId(r.getCustomer().getId());
        resp.setReservationTime(r.getReservationTime());
        resp.setGuests(r.getGuests());
        resp.setStatus(r.getStatus());
        return resp;
    }
}
