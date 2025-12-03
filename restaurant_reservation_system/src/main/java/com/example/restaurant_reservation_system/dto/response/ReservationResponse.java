package com.example.restaurant_reservation_system.dto.response;

import com.example.restaurant_reservation_system.model.Reservation;

import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long customerId,
        String customerName,
        Long tableId,
        String tableName,
        LocalDateTime reservationTime,
        LocalDateTime reservationEndTime,
        int numberOfGuests,
        Reservation.Status status
) {
    public static ReservationResponse fromEntity(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getCustomer().getId(),
                reservation.getCustomer().getFullName(),
                reservation.getTable().getId(),
                reservation.getTable().getTableNumber(),
                reservation.getReservationTime(),
                reservation.getReservationEndTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus()
        );
    }
}

