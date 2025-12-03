package com.restaurant.reservation_api.constants;

public class ReservationConstants {

    public static final int MIN_RESERVATION_DURATION_MINUTES = 60;
    public static final int MAX_RESERVATION_DURATION_MINUTES = 240;
    public static final int MAX_ADVANCE_BOOKING_DAYS = 90;

    public static final int DEFAULT_OPEN_HOUR = 11;
    public static final int DEFAULT_CLOSE_HOUR = 22;

    public static final String RESERVATION_PREFIX = "RES";

    public static final int MAX_CONTINUOUS_BOOKING_MINUTES = 180;

    public static final int MIN_ADVANCE_BOOKING_MINUTES = 60;

    public static final int MIN_CANCELLATION_HOURS = 2;

    private ReservationConstants() {
        // banner constructor
    }
}