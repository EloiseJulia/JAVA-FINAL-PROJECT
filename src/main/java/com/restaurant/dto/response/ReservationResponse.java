package com.restaurant.dto.response;

import com.restaurant.entity.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {
    private Long id;
    private Long tableId;
    private String tableNumber;
    private Long restaurantId;
    private String restaurantName;
    private Long customerId;
    private String customerName;
    private LocalDateTime reservationTime;
    private int partySize;
    private ReservationStatus status;
    private LocalDateTime createdDate;
}