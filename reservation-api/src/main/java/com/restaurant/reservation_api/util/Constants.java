package com.restaurant.reservation_api.util;

public final class Constants {
    
    private Constants() {

    }
    

    public static final int MIN_TABLE_CAPACITY = 1;
    public static final int MAX_TABLE_CAPACITY = 20;
    public static final int MIN_GUESTS = 1;
    public static final int MAX_GUESTS = 50;
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MIN_NAME_LENGTH = 2;
    public static final int PHONE_LENGTH = 15;
    public static final int EMAIL_MAX_LENGTH = 100;


    public static final int MIN_TABLE_NUMBER_LENGTH = 1;
    public static final int MAX_TABLE_NUMBER_LENGTH = 20;
        

    public static final int RESERVATION_DURATION_MINUTES = 120; 
    public static final int BUFFER_TIME_MINUTES = 15; 
    public static final int SUGGESTION_TIME_INTERVAL_MINUTES = 30;
    public static final int MAX_SUGGESTION_COUNT = 3;

    public static final int SINGLE_ERROR_THRESHOLD = 1;

    public static final int MIN_RESERVATION_HOURS_IN_ADVANCE = 1;
    public static final int MAX_RESERVATION_DAYS_IN_ADVANCE = 30;
    public static final int TIME_SLOT_DURATION_MINUTES = 60;
    public static final String TIME_FORMAT = "HH:mm";
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm";
    

    public static final String ERROR_RESOURCE_NOT_FOUND = "Resource not found";
    public static final String ERROR_DOUBLE_BOOKING = "Table is already booked for this time";
    public static final String ERROR_EXCEEDS_CAPACITY = "Number of guests exceeds table capacity";
    public static final String ERROR_OUTSIDE_HOURS = "Reservation time is outside restaurant hours";
    public static final String ERROR_PAST_RESERVATION = "Cannot make reservation in the past";
    public static final String ERROR_INVALID_STATUS_TRANSITION = "Invalid status transition";
    public static final String ERROR_INVALID_DATE_FORMAT = "Invalid date format";
    public static final String ERROR_INVALID_TIME_FORMAT = "Invalid time format";
    

    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";
    public static final String PHONE_REGEX = "^[+]?[0-9]{10,15}$";
    
}