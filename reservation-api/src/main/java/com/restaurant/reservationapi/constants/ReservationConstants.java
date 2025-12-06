package com.restaurant.reservationapi.constants;

/**
 * Constants for reservation-related business rules.
 * Centralizes magic numbers and hardcoded values for better maintainability.
 */
public final class ReservationConstants {

    private ReservationConstants() {
        // Utility class - prevent instantiation
    }

    // -------- Time Constants --------
    
    /**
     * Duration of a reservation in hours.
     * Used for conflict checking and time slot generation.
     */
    public static final int RESERVATION_DURATION_HOURS = 2;
    
    /**
     * Maximum number of days in advance a reservation can be made.
     */
    public static final int MAX_RESERVATION_ADVANCE_DAYS = 30;

    // -------- Status Constants --------
    
    /**
     * Statuses that indicate an active reservation (used for conflict detection).
     */
    public static final String CONFLICTING_STATUSES = "PENDING, CONFIRMED";

    // -------- Validation Constants --------
    
    /**
     * Minimum number of guests for a reservation.
     */
    public static final int MIN_GUESTS = 1;
    
    /**
     * Maximum number of guests for a single reservation.
     */
    public static final int MAX_GUESTS = 20;
}
