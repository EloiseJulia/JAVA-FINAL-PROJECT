package com.restaurant.util;

/**
 * Application-wide constants
 */
public final class Constants {
    
    private Constants() {
        // Utility class - prevent instantiation
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    // Time-related constants
    /**
     * Default time slot duration in hours
     * Used for checking availability and conflict detection
     */
    public static final int DEFAULT_TIME_SLOT_DURATION_HOURS = 2;
    
    // Validation constants
    /**
     * Minimum number of guests allowed for a reservation
     */
    public static final int MIN_GUESTS = 1;
    
    /**
     * Maximum number of guests allowed per reservation
     */
    public static final int MAX_GUESTS = 20;
    
    /**
     * Minimum table capacity
     */
    public static final int MIN_TABLE_CAPACITY = 1;
    
    /**
     * Maximum table capacity
     */
    public static final int MAX_TABLE_CAPACITY = 20;
    
    // Business rules constants
    /**
     * Minimum hours in advance for booking
     * Reservations must be made at least this many hours before the reservation time
     */
    public static final int MIN_ADVANCE_BOOKING_HOURS = 0;
    
    /**
     * Maximum days in advance for booking
     */
    public static final int MAX_ADVANCE_BOOKING_DAYS = 90;
}

