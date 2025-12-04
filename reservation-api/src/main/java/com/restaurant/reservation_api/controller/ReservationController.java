package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.service.ReservationService;
import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * 接受 JSON 请求体，兼容 api-tests.http 的字段命名
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Reservation> create(@Valid @RequestBody CreateReservationRequest req) {
        Reservation r = reservationService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(r);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Reservation> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.cancel(id));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<Reservation> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.confirm(id));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Reservation> complete(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.complete(id));
    }
}
