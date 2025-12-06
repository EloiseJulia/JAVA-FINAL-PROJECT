package com.restaurant.reservation_api.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateReservationRequest {
    @NotBlank(message = "Date is required")
    private LocalDate date;

    @NotBlank(message = "Time is required")
    private LocalTime time;

    @Min(value = 1, message = "GuestCount is required")
    private Integer guestCount;

    @NotNull(message = "Tableid is required")
    private Long tableId;

    @NotNull(message = "CustomerId is required")
    private Long customerId;
}
