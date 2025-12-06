package com.restaurant.exception;

import java.time.LocalTime;

public class OutsideOperatingHoursException extends ValidationException {
    public OutsideOperatingHoursException(LocalTime openingTime, LocalTime closingTime) {
        super(String.format("Restaurant is only open from %s to %s", openingTime, closingTime));
    }
}
