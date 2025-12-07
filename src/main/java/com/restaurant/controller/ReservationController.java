
package com.restaurant.controller;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationDTO;
import com.restaurant.entity.Reservation;
import com.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationDTO> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {

        CreateReservationCommand command = createCommandFromRequest(request);
        Reservation reservation = reservationService.createReservation(command);
        ReservationDTO response = mapToReservationDTO(reservation);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationDTO> getReservation(@PathVariable Long id) {
        Reservation reservation = reservationService.getReservationById(id);
        ReservationDTO response = mapToReservationDTO(reservation);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ReservationDTO> cancelReservation(@PathVariable Long id) {
        Reservation reservation = reservationService.cancelReservation(id);
        ReservationDTO response = mapToReservationDTO(reservation);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReservationDTO>> getCustomerReservations(
            @PathVariable Long customerId) {

        List<Reservation> reservations = reservationService
                .getCustomerReservations(customerId);

        List<ReservationDTO> responses = mapToReservationDTOList(reservations);

        return ResponseEntity.ok(responses);
    }

    private CreateReservationCommand createCommandFromRequest(
            CreateReservationRequest request) {

        return new CreateReservationCommand(
                request.customerId(),
                request.tableId(),
                request.reservationTime(),
                request.numberOfGuests());
    }

    private ReservationDTO mapToReservationDTO(Reservation reservation) {
        String customerName = reservation.getCustomer().getName();
        String tableNumber = reservation.getTable().getTableNumber();
        String status = reservation.getStatus().toString();

        return new ReservationDTO(
                reservation.getId(),
                reservation.getReservationTime(),
                reservation.getNumberOfGuests(),
                status,
                customerName,
                tableNumber);
    }

    private List<ReservationDTO> mapToReservationDTOList(List<Reservation> reservations) {
        return reservations.stream()
                .map(this::mapToReservationDTO)
                .toList();
    }
}