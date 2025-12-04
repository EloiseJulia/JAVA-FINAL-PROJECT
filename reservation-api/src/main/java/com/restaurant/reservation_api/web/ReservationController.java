package com.restaurant.reservation_api.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restaurant.reservation_api.model.dto.CreateReservationRequest;
import com.restaurant.reservation_api.model.dto.ReservationView;
import com.restaurant.reservation_api.service.ReservationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reservations")
//  reservation controller
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationView> create(@Valid @RequestBody CreateReservationRequest req) {
        ReservationView view = reservationService.create(req);
        return ResponseEntity.status(201).body(view);
    }

    @GetMapping("/{id}")
    public ReservationView get(@PathVariable Long id) {
        return reservationService.get(id);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        reservationService.cancel(id);
        return ResponseEntity.ok().build();
    }
}
