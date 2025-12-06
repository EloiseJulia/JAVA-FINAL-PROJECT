package com.restaurant.controller;

import com.restaurant.dto.ReservationRequest;
import com.restaurant.dto.ReservationResponse;
import com.restaurant.model.Reservation;
import com.restaurant.service.CustomerService;
import com.restaurant.service.ReservationService;
import com.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final RestaurantService restaurantService;

    public ReservationController(ReservationService reservationService,
                                 RestaurantService restaurantService) {
        this.reservationService = reservationService;
        this.restaurantService = restaurantService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody ReservationRequest request,
                                                      UriComponentsBuilder uriBuilder) {
        Reservation reservation = toEntity(request);
        Reservation saved = reservationService.createReservation(
                request.restaurantId(), request.tableId(), request.customerId(), reservation);
        return ResponseEntity.created(
                        uriBuilder.path("/api/reservations/{id}").buildAndExpand(saved.getId()).toUri())
                .body(toResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(reservationService.getById(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        reservationService.cancel(id);
        return ResponseEntity.noContent().build();
    }

    private Reservation toEntity(ReservationRequest request) {
        Reservation reservation = new Reservation();
        reservation.setReservationTime(request.reservationTime());
        reservation.setNumberOfGuests(request.numberOfGuests());
        return reservation;
    }

    private ReservationResponse toResponse(Reservation reservation) {
        String restaurantName = restaurantService.getById(
                        reservation.getTable().getRestaurant().getId()).getName();
        String customerName = reservation.getCustomer().getFirstName() + " "
                + reservation.getCustomer().getLastName();
        return new ReservationResponse(
                reservation.getId(),
                restaurantName,
                customerName.trim(),
                reservation.getTable().getTableNumber(),
                reservation.getReservationTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus().name()
        );
    }
}
