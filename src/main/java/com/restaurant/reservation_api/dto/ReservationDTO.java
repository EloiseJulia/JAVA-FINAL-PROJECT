package com.restaurant.reservation_api.dto;

import com.restaurant.reservation_api.entity.ReservationStatus;
import java.time.LocalDateTime;

public record ReservationDTO(
    Long id,
    CustomerDTO customer,
    RestaurantDTO restaurant,
    TableDTO table,
    LocalDateTime reservationDateTime,
    Integer numberOfGuests,
    ReservationStatus status,
    String specialRequests
) {
}

