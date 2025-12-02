package com.restaurant.controller;

import com.restaurant.model.dto.request.CreateReservationRequest;
import com.restaurant.model.dto.request.UpdateReservationRequest;
import com.restaurant.model.dto.response.ReservationResponse;
import com.restaurant.model.dto.response.SuccessResponse;
import com.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    /**
     * 创建新预订
     * POST /api/reservations
     */
    @PostMapping
    public ResponseEntity<SuccessResponse<ReservationResponse>> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {
        log.info("POST /api/reservations - Creating new reservation");
        ReservationResponse reservation = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.of("Reservation created successfully", reservation));
    }

    /**
     * 获取预订详情
     * GET /api/reservations/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<ReservationResponse>> getReservationById(@PathVariable Long id) {
        log.info("GET /api/reservations/{} - Fetching reservation details", id);
        ReservationResponse reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(SuccessResponse.of("Reservation retrieved successfully", reservation));
    }

    /**
     * 取消预订
     * PUT /api/reservations/{id}/cancel
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<SuccessResponse<ReservationResponse>> cancelReservation(@PathVariable Long id) {
        log.info("PUT /api/reservations/{}/cancel - Cancelling reservation", id);
        ReservationResponse reservation = reservationService.cancelReservation(id);
        return ResponseEntity.ok(SuccessResponse.of("Reservation cancelled successfully", reservation));
    }

    /**
     * 确认预订
     * PUT /api/reservations/{id}/confirm
     */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<SuccessResponse<ReservationResponse>> confirmReservation(@PathVariable Long id) {
        log.info("PUT /api/reservations/{}/confirm - Confirming reservation", id);
        ReservationResponse reservation = reservationService.confirmReservation(id);
        return ResponseEntity.ok(SuccessResponse.of("Reservation confirmed successfully", reservation));
    }

    /**
     * 获取顾客的预订历史
     * GET /api/reservations/customer/{customerId}
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<SuccessResponse<List<ReservationResponse>>> getCustomerReservations(
            @PathVariable Long customerId) {
        log.info("GET /api/reservations/customer/{} - Fetching customer reservations", customerId);
        List<ReservationResponse> reservations = reservationService.getCustomerReservations(customerId);
        return ResponseEntity.ok(SuccessResponse.of("Customer reservations retrieved successfully", reservations));
    }

    /**
     * 获取餐厅在特定日期的预订
     * GET /api/reservations/restaurant/{restaurantId}?date=2024-01-01
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<SuccessResponse<List<ReservationResponse>>> getRestaurantReservationsByDate(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        log.info("GET /api/reservations/restaurant/{}?date={} - Fetching restaurant reservations",
                restaurantId, date);
        List<ReservationResponse> reservations = reservationService.getRestaurantReservationsByDate(restaurantId, date);
        return ResponseEntity.ok(SuccessResponse.of("Restaurant reservations retrieved successfully", reservations));
    }

    /**
     * 更新预订
     * PUT /api/reservations/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<SuccessResponse<ReservationResponse>> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReservationRequest request) {
        log.info("PUT /api/reservations/{} - Updating reservation", id);
        ReservationResponse reservation = reservationService.updateReservation(id, request);
        return ResponseEntity.ok(SuccessResponse.of("Reservation updated successfully", reservation));
    }
}
