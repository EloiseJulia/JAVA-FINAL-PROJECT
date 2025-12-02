package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // 1. 创建预约 (最核心功能)
    // POST http://localhost:8080/api/reservations
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody CreateReservationRequest request) {
        Reservation reservation = reservationService.createReservation(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(new ReservationResponse(reservation));
    }

    // 2. 获取预约详情
    // GET http://localhost:8080/api/reservations/1
    /*
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        // 这里你可能需要在 Service 里加一个 getReservationById 方法，或者直接用 repository
        // 为了方便，我们假设 Service 里还没写，我们可以暂时先空着，或者你去 Service 补一个 getById
        // 按照之前的进度，我们先不写这个，专注在 create 上。
        return ResponseEntity.notFound().build(); // 占位符
    }
    */
}
    