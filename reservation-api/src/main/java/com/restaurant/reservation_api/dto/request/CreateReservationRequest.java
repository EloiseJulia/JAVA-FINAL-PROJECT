package com.restaurant.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CreateReservationRequest {
    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    @NotNull(message = "桌子ID不能为空")
    private Long tableId;

    @FutureOrPresent(message = "不能预订过去的时间")
    private LocalDate reservationDate;

    @Min(0)
    @Max(4)
    private int timeSlot; // 0=12:00, 1=14:00, 2=16:00,3=18:00,4=20:00

    @Min(1)
    @Max(20)
    private int guestCount;
}