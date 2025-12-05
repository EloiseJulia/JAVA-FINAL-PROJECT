package com.restaurant.reservationapi.config;

public class AppConstraints {

    public static final int MIN_TABLE_NUMBER = 1;
    public static final int MAX_TABLE_NUMBER = 999;
    public static final int MIN_TABLE_CAPACITY = 1;
    public static final int MAX_TABLE_CAPACITY = 20;

    public static final int MIN_GUESTS = 1;
    public static final int MAX_GUESTS = 20;
    public static final int RESERVATION_DURATION_HOURS = 2;

    public static final int SLOT_DURATION_HOURS = 2;
    public static final int TIME_SLOT_INTERVAL_MINUTES = 30;
    public static final int MINUTES_IN_HALF_HOUR = 30;

    private AppConstraints() {}
}
