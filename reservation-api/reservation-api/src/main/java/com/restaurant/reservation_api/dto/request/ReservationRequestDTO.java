package com.restaurant.reservation_api.dto.request;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class ReservationRequestDTO {

    @NotNull
    private Long tableId;

    @NotNull
    private Long customerId;

    @NotNull
    private LocalDateTime reservationTime;

    @Min(1)
    private int numberOfGuests;

    // Getters and Setters
}
