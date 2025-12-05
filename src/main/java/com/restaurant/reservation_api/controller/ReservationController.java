package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.CreateReservationRequest;
import com.restaurant.reservation_api.dto.ReservationDTO;
import com.restaurant.reservation_api.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "预订管理API")
@SecurityRequirement(name = "bearerAuth")
public class ReservationController {
    
    private final ReservationService reservationService;
    
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }
    
    @PostMapping
    @Operation(summary = "创建预订", description = "创建新的餐厅预订（需要认证）")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ReservationDTO> createReservation(@Valid @RequestBody CreateReservationRequest request) {
        ReservationDTO reservation = reservationService.createReservation(request);
        return new ResponseEntity<>(reservation, HttpStatus.CREATED);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取预订详情", description = "根据ID获取预订详细信息（需要认证）")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ReservationDTO> getReservationById(@PathVariable Long id) {
        ReservationDTO reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(reservation);
    }
    
    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消预订", description = "取消指定的预订（需要认证）")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ReservationDTO> cancelReservation(@PathVariable Long id) {
        ReservationDTO reservation = reservationService.cancelReservation(id);
        return ResponseEntity.ok(reservation);
    }
    
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "获取客户预订历史", description = "获取指定客户的所有预订（需要认证）")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<ReservationDTO>> getCustomerReservations(@PathVariable Long customerId) {
        List<ReservationDTO> reservations = reservationService.getCustomerReservations(customerId);
        return ResponseEntity.ok(reservations);
    }
}

