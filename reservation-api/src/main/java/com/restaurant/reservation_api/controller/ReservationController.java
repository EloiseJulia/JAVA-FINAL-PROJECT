package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.ReservationRequestDto;
import com.restaurant.reservation_api.dto.response.ReservationResponseDto;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationResponseDto> createReservation(@Valid @RequestBody ReservationRequestDto dto) {
        ReservationResponseDto response = reservationService.createReservation(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ✅ 新增：获取单个预约详情（用于 GET /api/reservations/1）
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponseDto> getReservation(@PathVariable Long id) {
        ReservationResponseDto response = reservationService.getReservationById(id);
        return ResponseEntity.ok(response);
    }

    // ✅ 新增：取消预约（DELETE /api/reservations/1）
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build(); // 返回 204 No Content
    }
}