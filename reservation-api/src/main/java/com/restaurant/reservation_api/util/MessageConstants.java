package com.restaurant.reservation_api.util;

public class MessageConstants {
    public static final String EMAIL_ALREADY_EXISTS = "Email already exists";
    public static final String CUSTOMER_NOT_FOUND = "Customer not found";
    public static final String RESTAURANT_NOT_FOUND = "Restaurant not found";
    public static final String RESERVATION_NOT_FOUND = "Reservation not found";
    public static final String TABLE_NOT_FOUND = "Table not found";
    public static final String INVALID_CREDENTIALS = "Invalid credentials";

    public static final String DUPLICATE_TABLE_NUMBER = "Duplicate table numbers in request";
    public static final String CAPACITY_EXCEEDED = "Table capacity exceeded";
    public static final String TABLE_CONFLICT = "Table already booked for this time slot";
    public static final String OUTSIDE_HOURS = "Reservation time is outside opening hours";
    public static final String PAST_TIME = "Reservation cannot be in the past";
    public static final String CANNOT_CANCEL = "Cannot cancel this reservation";
    public static final String INVALID_STATUS = "Invalid status";
    public static final String INVALID_TRANSITION = "Invalid status transition";
    public static final String INVALID_TIME_RANGE = "Closing time must be after opening time";

    public static final String REVIEW_ONLY_COMPLETED = "Only completed reservations can be reviewed";
    public static final String REVIEW_ALREADY_EXISTS = "This reservation has already been reviewed";
}