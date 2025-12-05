package com.restaurant.reservation_api.config;


public class ApplicationConstants {
    
    // Restaurant constants
    public static final int RESTAURANT_MIN_OPENING_HOURS = 1;
    public static final int RESTAURANT_MAX_OPENING_HOURS = 24;
    public static final String DEFAULT_TIME_ZONE = "Asia/Shanghai";
    
    // Table constants
    public static final int TABLE_MIN_CAPACITY = 1;
    public static final int TABLE_MAX_CAPACITY = 20;
    public static final String DEFAULT_TABLE_NUMBER_PREFIX = "T-";
    
    // Reservation constants
    public static final int RESERVATION_MIN_GUESTS = 1;
    public static final int RESERVATION_MAX_GUESTS = 20;
    public static final int RESERVATION_DURATION_HOURS = 2;
    public static final int MAX_RESERVATIONS_PER_CUSTOMER_PER_DAY = 3;
    public static final int ADVANCE_RESERVATION_DAYS = 30;
    
    // Time slot constants
    public static final int TIME_SLOT_DURATION_MINUTES = 30;
    public static final int OPENING_HOUR = 11;
    public static final int CLOSING_HOUR = 22;
    
    // Validation constants
    public static final int CUSTOMER_NAME_MIN_LENGTH = 2;
    public static final int CUSTOMER_NAME_MAX_LENGTH = 100;
    public static final int CUSTOMER_EMAIL_MAX_LENGTH = 100;
    public static final int CUSTOMER_PHONE_MAX_LENGTH = 20;
    public static final int RESTAURANT_NAME_MIN_LENGTH = 2;
    public static final int RESTAURANT_NAME_MAX_LENGTH = 100;
    public static final int RESTAURANT_ADDRESS_MIN_LENGTH = 5;
    public static final int RESTAURANT_ADDRESS_MAX_LENGTH = 200;
    public static final int RESTAURANT_PHONE_MAX_LENGTH = 20;
    
    // API constants
    public static final String API_BASE_PATH = "/api";
    public static final String API_VERSION = "v1";
    public static final String CONTENT_TYPE_JSON = "application/json";
    
    private ApplicationConstants() {
        throw new UnsupportedOperationException("Utility class");
    }
}