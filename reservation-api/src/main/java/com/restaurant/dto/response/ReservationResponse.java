package com.restaurant.dto.response;

import com.restaurant.entity.Reservation;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long tableId,
        String tableNumber,
        Long customerId,
        String customerName,
        LocalDate date,
        LocalDateTime startTime,
        int guestCount,
        String status,
        LocalDateTime createdAt) {
    public static ReservationResponse from(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getTable().getId(),
                r.getTable().getTableNumber(),
                r.getCustomer().getId(),
                r.getCustomer().getName(),
                r.getReservationDate(),
                r.getReservationTime(),
                r.getGuestCount(),
                r.getStatus().name(),
                r.getCreatedAt());
    }
}