package com.restaurant.controller;

import com.restaurant.model.Reservation;
import com.restaurant.model.Table;
import com.restaurant.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    // 1. 创建预订
    @PostMapping
    public Reservation createReservation(@RequestParam Long customerId,
                                         @RequestParam Long tableId,
                                         @RequestParam String reservationTime,
                                         @RequestParam int guests) {
        LocalDateTime time = LocalDateTime.parse(reservationTime);
        return reservationService.createReservation(customerId, tableId, time, guests);
    }

    // 2. 取消预订
    @PostMapping("/{reservationId}/cancel")
    public Reservation cancelReservation(@PathVariable Long reservationId) {
        return reservationService.cancelReservation(reservationId);
    }

    // 3. 确认预订
    @PostMapping("/{reservationId}/confirm")
    public Reservation confirmReservation(@PathVariable Long reservationId) {
        return reservationService.confirmReservation(reservationId);
    }

    // 4. 到店完成
    @PostMapping("/{reservationId}/complete")
    public Reservation completeReservation(@PathVariable Long reservationId) {
        return reservationService.completeReservation(reservationId);
    }

    // 5. 查询用户所有预订
    @GetMapping("/customer/{customerId}")
    public List<Reservation> getReservationsByCustomer(@PathVariable Long customerId) {
        return reservationService.getReservationsByCustomer(customerId);
    }

    // 6. 查询空桌
    @GetMapping("/availability")
    public List<Table> checkAvailability(@RequestParam Long restaurantId,
                                         @RequestParam String reservationTime,
                                         @RequestParam int guests) {
        LocalDateTime time = LocalDateTime.parse(reservationTime);
        return reservationService.checkAvailability(restaurantId, time, guests);
    }
}
