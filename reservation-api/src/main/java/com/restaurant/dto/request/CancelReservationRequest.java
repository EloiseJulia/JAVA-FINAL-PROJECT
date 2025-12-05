package com.restaurant.dto.request;

import jakarta.validation.constraints.NotNull;

public class CancelReservationRequest {
    @NotNull
    public Long reservationId;
}
