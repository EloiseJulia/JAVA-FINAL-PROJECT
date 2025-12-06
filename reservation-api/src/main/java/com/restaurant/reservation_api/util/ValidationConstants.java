package com.restaurant.reservation_api.util;

/**
 * Constants for validation rules across the application.
 * Centralizes magic numbers and validation constraints.
 */
public final class ValidationConstants {
    
    // Guest count constraints
    public static final int MIN_GUEST_COUNT = 1;
    public static final int MIN_TABLE_CAPACITY = 1;
    
    // Phone number constraints
    public static final int MIN_PHONE_LENGTH = 10;
    public static final int MAX_PHONE_LENGTH = 20;
    public static final String PHONE_NUMBER_PATTERN = "^[0-9]{10,20}$";
    
    // Name length constraints
    public static final int MAX_CUSTOMER_NAME_LENGTH = 100;
    public static final int MAX_RESTAURANT_NAME_LENGTH = 100;
    public static final int MAX_RESTAURANT_ADDRESS_LENGTH = 255;
    public static final int MAX_TABLE_NUMBER_LENGTH = 10;
    
    private ValidationConstants() {
        // Utility class - prevent instantiation
    }
}

