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

    // TODO: 添加其他端点，如GET /{id}查看详情、DELETE /{id}取消预订
    // 示例：取消预订（需在服务层添加cancelReservation方法）
    // @DeleteMapping("/{id}")
    // public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
    // reservationService.cancelReservation(id);
    // return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    // }
}