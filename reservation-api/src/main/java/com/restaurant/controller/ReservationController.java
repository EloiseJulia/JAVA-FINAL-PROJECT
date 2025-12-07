package com.restaurant.controller;

import com.restaurant.dto.reservation.ReservationRequestDTO;
import com.restaurant.dto.reservation.ReservationResponseDTO;
import com.restaurant.mapper.ReservationMapper;
import com.restaurant.model.ReservationStatus;
import com.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    /** Create a reservation */
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReservationResponseDTO> createReservation(
            @Valid @RequestBody ReservationRequestDTO request) {

        var reservation = reservationService.createReservation(
                request.getCustomerName(),
                request.getPhoneSuffix(),
                request.getTableId(),
                request.getReservationTime(),
                request.getNumberOfGuests());

        return ResponseEntity.status(HttpStatus.CREATED).body(ReservationMapper.toDTO(reservation));
    }

    /** Cancel reservation by ID */
    @DeleteMapping("/{reservationId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long reservationId) {
        reservationService.cancelReservation(reservationId);
        return ResponseEntity.noContent().build();
    }

    /** Get reservations by customer ID */
    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<List<ReservationResponseDTO>> getByCustomer(
            @PathVariable Long customerId) {

        var list = reservationService.getReservationsByCustomer(customerId)
                .stream()
                .map(ReservationMapper::toDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(list);
    }

    /** Get reservations by status */
    @GetMapping("/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ReservationResponseDTO>> getByStatus(
            @RequestParam ReservationStatus status) {

        var list = reservationService.getReservationsByStatus(status)
                .stream()
                .map(ReservationMapper::toDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(list);
    }

    /** Mark reservation as completed */
    @PutMapping("/complete/{reservationId}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER') or hasRole('ADMIN')")
    public ResponseEntity<Void> completeReservation(@PathVariable Long reservationId) {
        reservationService.completeReservation(reservationId);
        return ResponseEntity.noContent().build();
    }
}
