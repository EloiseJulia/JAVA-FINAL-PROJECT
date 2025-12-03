package com.restaurant.reservation_api.dto;

import lombok.Value;
import java.time.LocalDateTime;

@Value
public class ReservationDTO {
    Long id;
    Long customerId;
    Long tableId;
    LocalDateTime reservationTime;
    int guests;
    String status;
}