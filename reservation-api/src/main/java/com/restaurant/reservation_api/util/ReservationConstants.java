package com.restaurant.reservation_api.util;

import java.util.Arrays;
import java.util.List;

import com.restaurant.reservation_api.model.ReservationStatus;

/**
 * Constants related to reservation business logic.
 */
public final class ReservationConstants {
    
    /**
     * Active reservation statuses that prevent double-booking.
     * Reservations with these statuses are considered "booked".
     */
    public static final List<ReservationStatus> ACTIVE_RESERVATION_STATUSES = Arrays.asList(
        ReservationStatus.PENDING,
        ReservationStatus.CONFIRMED
    );
    
    private ReservationConstants() {
        // Utility class - prevent instantiation
    }
}

