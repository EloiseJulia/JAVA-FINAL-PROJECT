package com.restaurant.exception;

import com.restaurant.model.ReservationStatus;

public class InvalidReservationStatusException extends ValidationException {
    public InvalidReservationStatusException(ReservationStatus currentStatus, ReservationStatus requiredStatus) {
        super(String.format("Reservation is %s, but needs to be %s", currentStatus, requiredStatus));
    }

    public InvalidReservationStatusException(ReservationStatus currentStatus, String operation) {
        super(String.format("Cannot %s a %s reservation", operation, currentStatus));
    }
}
