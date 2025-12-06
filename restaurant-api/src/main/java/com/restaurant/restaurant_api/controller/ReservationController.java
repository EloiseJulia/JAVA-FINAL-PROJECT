package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.request.CreateReservationRequest;
import com.restaurant.restaurant_api.dto.response.ReservationResponse;
import com.restaurant.restaurant_api.model.Reservation;
import com.restaurant.restaurant_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // Create -> 201 Created
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody CreateReservationRequest req) {
        Reservation r = reservationService.createReservation(
                req.getCustomerId(),
                req.getTableId(),
                req.getReservationTime(),
                req.getNumberOfGuests()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponseDTO(r));
    }

    // List all -> 200 OK
    @GetMapping
    public ResponseEntity<List<ReservationResponse>> getAll() {
        List<ReservationResponse> list = reservationService.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    // Get by id
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponseDTO(reservationService.findById(id)));
    }

    // Get by customer
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReservationResponse>> getByCustomer(@PathVariable Long customerId) {
        List<ReservationResponse> list = reservationService.findByCustomer(customerId).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    // Cancel -> PUT /{id}/cancel
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancel(@PathVariable Long id) {
        Reservation r = reservationService.cancelReservation(id);
        return ResponseEntity.ok(toResponseDTO(r));
    }

    // Mapper 方法：将 Entity 转换为 DTO
    private ReservationResponse toResponseDTO(Reservation r) {
        ReservationResponse dto = new ReservationResponse();
        dto.setId(r.getId());
        dto.setCustomerId(r.getCustomer() != null ? r.getCustomer().getId() : null);
        dto.setTableId(r.getTable() != null ? r.getTable().getId() : null);
        
        // 注意：这里多级 get 可能会产生 NullPointerException，建议简单判空
        if (r.getTable() != null && r.getTable().getRestaurant() != null) {
            dto.setRestaurantId(r.getTable().getRestaurant().getId());
        }
        
        dto.setReservationTime(r.getReservationTime());
        dto.setPartySize(r.getNumberOfGuests());
        dto.setStatus(r.getStatus());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setUpdatedAt(r.getUpdatedAt());
        return dto;
    }
}