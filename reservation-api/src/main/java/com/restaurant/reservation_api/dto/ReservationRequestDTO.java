// src/main/java/com/restaurant/reservation_api/dto/ReservationRequestDTO.java
package com.restaurant.reservation_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * DTO for creating a reservation.
 */
@Data
public class ReservationRequestDTO {
    @NotNull
    private Long restaurantId;

    @NotNull
    private Long tableId;

    @NotNull
    private LocalDateTime reservationTime;

    @Min(1)
    private int guests;

    @NotNull
    private String customerName;

    @Email
    @NotNull
    private String customerEmail;

    private String customerPhone;
}