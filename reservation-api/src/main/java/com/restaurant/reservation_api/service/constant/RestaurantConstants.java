package com.restaurant.reservation_api.service.constant;

public final class RestaurantConstants {
    
    private RestaurantConstants() {}
    
    public static final int TIME_SLOT_DURATION_HOURS = 2;
    public static final int MAX_RESERVATION_HOURS_AHEAD = 30 * 24;
    public static final int MIN_RESERVATION_HOURS_AHEAD = 1;
    
    public static final int MIN_TABLE_CAPACITY = 1;
    public static final int MAX_TABLE_CAPACITY = 20;
    public static final int MAX_PARTY_SIZE = 20;
    public static final int MIN_PARTY_SIZE = 1;
    
    public static final String TIME_FORMAT = "HH:mm";
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    
    public static final String ERROR_RESTAURANT_NOT_FOUND = "Restaurant not found with id: ";
    public static final String ERROR_TABLE_NOT_FOUND = "Table not found with id: ";
    public static final String ERROR_CUSTOMER_NOT_FOUND = "Customer not found with id: ";
    public static final String ERROR_RESERVATION_NOT_FOUND = "Reservation not found with id: ";
    public static final String ERROR_DOUBLE_BOOKING = "Table is already booked for the selected time slot";
    public static final String ERROR_CAPACITY_EXCEEDED = "Number of guests exceeds table capacity";
    public static final String ERROR_OUTSIDE_HOURS = "Reservation time is outside restaurant operating hours";
    public static final String ERROR_PAST_RESERVATION = "Cannot make reservation in the past";
    public static final String ERROR_INVALID_CANCELLATION = "Only PENDING or CONFIRMED reservations can be cancelled";
    public static final String ERROR_EMAIL_ALREADY_EXISTS = "Customer with this email already exists";
}