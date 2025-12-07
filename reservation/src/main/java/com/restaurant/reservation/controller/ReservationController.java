package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.ReservationRequest;
import com.restaurant.reservation.dto.ReservationResponse;
import com.restaurant.reservation.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations") // RESTful URL
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // 1. 创建预订 (POST /api/reservations)
    // ⭐️ 保留 @Valid：确保创建时所有数据是完整的且日期是未来的。
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody ReservationRequest request) {
        ReservationResponse response = reservationService.createReservation(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED); // 201 Created
    }

    // 2. 取消预订 (PATCH /api/reservations/{id}/cancel)
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id) {
        ReservationResponse response = reservationService.cancelReservation(id);
        return ResponseEntity.ok(response); // 200 OK
    }

    // 3. 查询单个预订详情 (GET /api/reservations/{id})
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        ReservationResponse response = reservationService.getReservationById(id);
        return ResponseEntity.ok(response); // 200 OK
    }

    /**
     * * ⭐️ 关键修复：预订的部分更新接口 (PATCH /api/reservations/{id})
     * 移除 @Valid：允许部分更新请求体不完整，并绕过 @Future 等严格校验。
     * 校验责任已转移到 ReservationService 中。
     */
    @PatchMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(@PathVariable Long id,
            @RequestBody ReservationRequest request) { // ⚠️ 注意：移除了 @Valid
        // 调用 Service 层处理部分更新
        ReservationResponse response = reservationService.updateReservation(id, request);
        return ResponseEntity.ok(response); // 200 OK
    }

    // 4. 手动完成预订 (PATCH /api/reservations/{id}/complete)
    @PatchMapping("/{id}/complete")
    public ResponseEntity<ReservationResponse> completeReservation(@PathVariable Long id) {
        // 调用 Service 层的新方法
        ReservationResponse response = reservationService.completeReservation(id);

        // 返回 200 OK 和更新后的预订详情
        return ResponseEntity.ok(response);
    }
}