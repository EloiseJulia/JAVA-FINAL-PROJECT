package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.service.ReservationService;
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

    // 1. 创建预约
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody CreateReservationRequest request) {
        Reservation reservation = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ReservationResponse(reservation));
    }

    // 2. ✅ 新增：获取预约详情
    // GET http://localhost:8080/api/reservations/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        Reservation reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(new ReservationResponse(reservation));
    }

    // 3. ✅ 新增：取消预约
    // PUT http://localhost:8080/api/reservations/{id}/cancel
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id) {
        Reservation reservation = reservationService.cancelReservation(id);
        return ResponseEntity.ok(new ReservationResponse(reservation));
    }

    // 4. ✅ 新增：查看客户的预约历史
    // GET http://localhost:8080/api/reservations/customer/{customerId}
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ReservationResponse>> getCustomerReservations(@PathVariable Long customerId) {
        List<Reservation> reservations = reservationService.getCustomerReservations(customerId);
        
        // 将 Entity List 转换为 DTO List
        List<ReservationResponse> response = reservations.stream()
            .map(ReservationResponse::new)
            .collect(Collectors.toList());
            
        return ResponseEntity.ok(response);
    }

    // ✅ 新增：确认预约接口
    // PUT http://localhost:8080/api/reservations/{id}/confirm
    @PutMapping("/{id}/confirm")
    public ResponseEntity<ReservationResponse> confirmReservation(@PathVariable Long id) {
        Reservation reservation = reservationService.confirmReservation(id);
        return ResponseEntity.ok(new ReservationResponse(reservation));
    }

    // ✅ 新增：完成预约接口
    // PUT http://localhost:8080/api/reservations/{id}/complete
    @PutMapping("/{id}/complete")
    public ResponseEntity<ReservationResponse> completeReservation(@PathVariable Long id) {
        Reservation reservation = reservationService.completeReservation(id);
        return ResponseEntity.ok(new ReservationResponse(reservation));
    }
}