package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.ReservationStatus;
import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        LocalDateTime reservationTime,
        int guests,
        ReservationStatus status,
        Long customerId,
        String customerName,
        Long tableId,
        int tableNumber,
        Long restaurantId,
        String restaurantName
) {
    public static ReservationResponse from(com.restaurant.reservation_api.model.Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getReservationTime(),
                r.getGuests(),
                r.getStatus(),
                r.getCustomer().getId(),
                r.getCustomer().getName(),
                r.getTable().getId(),
                r.getTable().getTableNumber(),
                r.getTable().getRestaurant().getId(),
                r.getTable().getRestaurant().getName()
        );
    }
}