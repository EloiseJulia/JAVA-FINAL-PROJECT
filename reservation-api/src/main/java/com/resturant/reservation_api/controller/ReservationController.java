package com.resturant.reservation_api.controller;

import com.resturant.reservation_api.dto.request.CreateReservationRequest;
import com.resturant.reservation_api.dto.request.UpdateReservationRequest;
import com.resturant.reservation_api.dto.response.ReservationResponse;
import com.resturant.reservation_api.service.ReservationService;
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

    /**
     * 获取所有预订
     */
    @GetMapping
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        List<ReservationResponse> reservations = reservationService.getAllReservations();
        return ResponseEntity.ok(reservations);
    }

    /**
     * 根据ID获取预订详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * 创建预订
     */
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse reservation = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }

    /**
     * 更新预订
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReservationRequest request) {
        ReservationResponse reservation = reservationService.updateReservation(id, request);
        return ResponseEntity.ok(reservation);
    }

    /**
     * 取消预订
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 确认预订
     */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<ReservationResponse> confirmReservation(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.confirmReservation(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * 完成预订
     */
    @PutMapping("/{id}/complete")
    public ResponseEntity<ReservationResponse> completeReservation(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.completeReservation(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * 标记为未出现
     */
    @PutMapping("/{id}/no-show")
    public ResponseEntity<ReservationResponse> markAsNoShow(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.markAsNoShow(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * 获取餐厅的所有预订
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<ReservationResponse>> getRestaurantReservations(
            @PathVariable Long restaurantId) {
        List<ReservationResponse> reservations = reservationService.getRestaurantReservations(restaurantId);
        return ResponseEntity.ok(reservations);
    }
}
