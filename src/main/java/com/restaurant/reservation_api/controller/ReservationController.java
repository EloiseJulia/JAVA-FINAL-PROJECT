package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    
    private final ReservationService reservationService;
    
    @Autowired
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }
    
    @PostMapping
    public ResponseEntity<Reservation> createReservation(
            @RequestParam Long customerId,
            @RequestParam Integer tableId,
            @RequestParam LocalDateTime reservationTime,
            @RequestParam Byte peopleQuantity) {
        
        Reservation reservation = reservationService.createReservation(
            customerId, tableId, reservationTime, peopleQuantity);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }
    
    @GetMapping
    public ResponseEntity<List<Reservation>> getAllReservations() {
        List<Reservation> reservations = reservationService.getAllReservations();
        return ResponseEntity.ok(reservations);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable Long id) {
        Reservation reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(reservation);
    }
    
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Reservation>> getReservationsByCustomer(@PathVariable Long customerId) {
        List<Reservation> reservations = reservationService.getReservationsByCustomer(customerId);
        return ResponseEntity.ok(reservations);
    }
    
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<Reservation>> getReservationsByRestaurant(@PathVariable Integer restaurantId) {
        List<Reservation> reservations = reservationService.getReservationsByRestaurant(restaurantId);
        return ResponseEntity.ok(reservations);
    }
    
    @PutMapping("/{id}/confirm")
    public ResponseEntity<Reservation> confirmReservation(@PathVariable Long id) {
        Reservation reservation = reservationService.confirmReservation(id);
        return ResponseEntity.ok(reservation);
    }
    
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Reservation> cancelReservation(@PathVariable Long id) {
        Reservation reservation = reservationService.cancelReservation(id);
        return ResponseEntity.ok(reservation);
    }
    
    @PutMapping("/{id}/complete")
    public ResponseEntity<Reservation> completeReservation(@PathVariable Long id) {
        Reservation reservation = reservationService.completeReservation(id);
        return ResponseEntity.ok(reservation);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/availability")
    public ResponseEntity<List<Reservation>> checkTableAvailability(
            @RequestParam Integer tableId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        
        List<Reservation> conflicts = reservationService.checkTableAvailability(tableId, startTime, endTime);
        return ResponseEntity.ok(conflicts);
    }
    
    @GetMapping("/overdue")
    public ResponseEntity<List<Reservation>> getOverdueReservations() {
        List<Reservation> overdueReservations = reservationService.getOverdueReservations();
        return ResponseEntity.ok(overdueReservations);
    }
}