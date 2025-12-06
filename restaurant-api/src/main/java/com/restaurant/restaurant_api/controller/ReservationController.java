package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.request.CreateReservationRequest;
import com.restaurant.restaurant_api.dto.response.ReservationResponse;
import com.restaurant.restaurant_api.model.Reservation;
import com.restaurant.restaurant_api.model.ReservationStatus;
import com.restaurant.restaurant_api.service.ReservationService;
import jakarta.validation.Valid;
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

    // 创建预订
    @PostMapping
    public ReservationResponse createReservation(@Valid @RequestBody CreateReservationRequest request) {
        Reservation r = reservationService.createReservation(
                request.getCustomerId(),
                request.getTableId(),
                request.getReservationTime(),
                request.getNumberOfGuests()
        );
        return toResponseDTO(r);
    }

    // 根据 ID 查询
    @GetMapping("/{id}")
    public ReservationResponse getReservation(@PathVariable Long id) {
        return toResponseDTO(reservationService.findById(id));
    }

    // 取消预订
    @PostMapping("/{id}/cancel")
    public ReservationResponse cancelReservation(@PathVariable Long id) {
        Reservation r = reservationService.cancelReservation(id);
        return toResponseDTO(r);
    }

    // 获取某个客户的所有预订
    @GetMapping("/customer/{customerId}")
    public List<ReservationResponse> getReservationsByCustomer(@PathVariable Long customerId) {
        return reservationService.findByCustomer(customerId).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // DTO 转换
    private ReservationResponse toResponseDTO(Reservation r) {
        ReservationResponse dto = new ReservationResponse();
        dto.setId(r.getId());
        dto.setCustomerId(r.getCustomer().getId());
        dto.setTableId(r.getTable().getId());
        dto.setReservationTime(r.getReservationTime());
        dto.setNumberOfGuests(r.getNumberOfGuests());
        dto.setStatus(r.getStatus());
        return dto;
    }
}
