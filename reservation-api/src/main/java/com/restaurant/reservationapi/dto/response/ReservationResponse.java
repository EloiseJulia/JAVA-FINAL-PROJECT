package com.restaurant.reservationapi.dto.response;

import com.restaurant.reservationapi.model.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {
    private Long id;
    private LocalDateTime reservationTime;
    private Integer numberOfGuests;
    private ReservationStatus status;
    private Long tableId;
    private Integer tableNumber;
    private Long restaurantId;
    private String restaurantName;
    private Long customerId;
    private String customerName;
}
