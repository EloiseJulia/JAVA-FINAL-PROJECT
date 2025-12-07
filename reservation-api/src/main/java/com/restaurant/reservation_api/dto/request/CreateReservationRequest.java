package com.restaurant.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CreateReservationRequest {
    @NotNull
    private Long customerId;
    @NotNull
    private Long tableId;
    @NotNull
    @FutureOrPresent
    private LocalDate reservationDate;
    @Min(0)
    @Max(4)
    private int timeSlot;
    @Min(1)
    @Max(20)
    private int guestCount;
}