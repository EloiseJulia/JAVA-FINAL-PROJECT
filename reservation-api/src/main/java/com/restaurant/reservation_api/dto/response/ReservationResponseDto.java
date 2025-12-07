package com.restaurant.reservation_api.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReservationResponseDto {
    private Long id;
    private LocalDateTime reservationTime;
    private Integer guests;
    private String status;

    private Long tableId;
    private Long customerId;

    private String tableNumber;
    private String customerName;
}