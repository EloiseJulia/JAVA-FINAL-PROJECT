package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        LocalDateTime reservationTime,
        Integer guestCount,
        ReservationStatus status,
        String customerName,
        Long tableId,
        Integer tableNumber) {
    public static ReservationResponse fromEntity(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationTime(),
                reservation.getGuestCount(),
                reservation.getStatus(),
                reservation.getCustomer().getFirstName() + " " + reservation.getCustomer().getLastName(),
                reservation.getTable().getId(),
                reservation.getTable().getTableNumber());
    }
}