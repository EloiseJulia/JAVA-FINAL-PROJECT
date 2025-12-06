package com.restaurant.exception;

import java.time.LocalDateTime;

public class PastReservationException extends ValidationException {
    public PastReservationException(LocalDateTime time) {
        super(String.format("Cannot make reservation in the past: %s", time));
    }
}