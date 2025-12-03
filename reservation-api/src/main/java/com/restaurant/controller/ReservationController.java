package com.restaurant.controller;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.service.ReservationService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * Create a reservation
     * Example call:
     * POST /reservations/create
     */
    @PostMapping("/create")
    public ResponseEntity<Reservation> createReservation(
            @RequestParam String customerName,
            @RequestParam String phoneSuffix,
            @RequestParam Long tableId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime time,
            @RequestParam int guests) {

        Reservation reservation = reservationService.createReservation(
                customerName, phoneSuffix, tableId, time, guests);

        return ResponseEntity.ok(reservation);
    }

    /**
     * Cancel reservation
     * Example:
     * DELETE /reservations/cancel?customerName=Zora&phoneSuffix=88&tableId=1
     */
    @DeleteMapping("/cancel")
    public ResponseEntity<Void> cancelReservation(
            @RequestParam String customerName,
            @RequestParam String phoneSuffix,
            @RequestParam Long tableId) {

        reservationService.cancelReservation(customerName, phoneSuffix, tableId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get reservations by customer ID
     * GET /reservations/customer/10
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Reservation>> getByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(reservationService.getReservationsByCustomer(customerId));
    }

    /**
     * Get reservations by status
     * GET /reservations/status?status=CONFIRMED
     */
    @GetMapping("/status")
    public ResponseEntity<List<Reservation>> getByStatus(
            @RequestParam ReservationStatus status) {

        return ResponseEntity.ok(reservationService.getReservationsByStatus(status));
    }

    /**
     * Mark reservation as completed
     * PUT /reservations/complete/5
     */
    @PutMapping("/complete/{reservationId}")
    public ResponseEntity<Void> completeReservation(@PathVariable Long reservationId) {
        reservationService.completeReservation(reservationId);
        return ResponseEntity.noContent().build();
    }
}
