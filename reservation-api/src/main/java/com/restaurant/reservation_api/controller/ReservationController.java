package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.service.ReservationService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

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
    public ResponseEntity<Reservation> create(@RequestBody CreateReservationRequest req) {
        LocalDateTime time = req.getReservationTime();
        return ResponseEntity
                .ok(reservationService.create(req.getTableId(), req.getCustomerId(), time, req.getGuests()));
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

    public static class CreateReservationRequest {
        private Long tableId;
        private Long customerId;
        private LocalDateTime reservationTime;
        private int guests;

        public Long getTableId() {
            return tableId;
        }

        public Long getCustomerId() {
            return customerId;
        }

        public LocalDateTime getReservationTime() {
            return reservationTime;
        }

        public int getGuests() {
            return guests;
        }

        public void setTableId(Long tableId) {
            this.tableId = tableId;
        }

        public void setCustomerId(Long customerId) {
            this.customerId = customerId;
        }

        public void setReservationTime(LocalDateTime reservationTime) {
            this.reservationTime = reservationTime;
        }

        public void setGuests(int guests) {
            this.guests = guests;
        }
    }
}
