package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.model.dto.ReservationRequestDTO;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    // 手动构造函数注入
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping // RESTful: 创建新资源使用 POST
    public ResponseEntity<Reservation> createReservation(@Valid @RequestBody ReservationRequestDTO request) {
        Reservation newReservation = reservationService.createReservation(request);
        // 返回 201 Created
        return new ResponseEntity<>(newReservation, HttpStatus.CREATED);
    }
    
    // 还需要添加 GET, DELETE (取消) 等其他 Reservation 端点
    
    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationDetails(@PathVariable Long id) {
        // 实际调用 service.findById()
        return new ResponseEntity<>(new Reservation(), HttpStatus.OK); 
    }
}