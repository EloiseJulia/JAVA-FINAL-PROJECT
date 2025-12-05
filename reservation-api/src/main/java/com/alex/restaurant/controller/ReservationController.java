package com.alex.restaurant.controller;

import com.alex.restaurant.dto.request.ReservationCreateRequest;
import com.alex.restaurant.dto.response.ReservationResponse;
import com.alex.restaurant.entity.ReservationStatus;  // FIXED: Added import for enum
import com.alex.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    // POST /reservations - Create (real implementation)
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody ReservationCreateRequest request) {
        return ResponseEntity.status(201).body(reservationService.createReservation(request));
    }

    // GET /reservations/{id} - Details (placeholder - add real getById in Service)
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        // TODO: Implement service.getById(id)
        ReservationResponse mock = ReservationResponse.builder()
                .id(id)
                .date(LocalDate.now())
                .startTime(LocalTime.of(18, 0))
                .status(ReservationStatus.PENDING)  // FIXED: Now resolved with import
                .guests(4)
                .tableNumber("Table 1")
                .customerName("John Doe")
                .build();
        return ResponseEntity.ok(mock);
    }

    // DELETE /reservations/{id} - Cancel (real)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();  // 204
    }

    // POST /reservations/{id}/confirm (placeholder)
    @PostMapping("/{id}/confirm")
    public ResponseEntity<ReservationResponse> confirmReservation(@PathVariable Long id) {
        // TODO: Implement service.confirm(id) - PENDING -> CONFIRMED
        ReservationResponse mock = ReservationResponse.builder()
                .id(id)
                .date(LocalDate.now())
                .startTime(LocalTime.of(18, 0))
                .status(ReservationStatus.CONFIRMED)  // FIXED: Now resolved
                .guests(4)
                .tableNumber("Table 1")
                .customerName("John Doe")
                .build();
        return ResponseEntity.ok(mock);
    }

    // POST /reservations/{id}/complete (placeholder)
    @PostMapping("/{id}/complete")
    public ResponseEntity<ReservationResponse> completeReservation(@PathVariable Long id) {
        // TODO: Implement service.complete(id) - CONFIRMED -> COMPLETED
        ReservationResponse mock = ReservationResponse.builder()
                .id(id)
                .date(LocalDate.now())
                .startTime(LocalTime.of(18, 0))
                .status(ReservationStatus.COMPLETED)  // FIXED: Now resolved
                .guests(4)
                .tableNumber("Table 1")
                .customerName("John Doe")
                .build();
        return ResponseEntity.ok(mock);
    }
}