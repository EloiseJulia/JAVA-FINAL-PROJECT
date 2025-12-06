package com.restaurant.reservationapi.config;

public class AppConstraints {
    public static final int NAME_MIN_LENGTH = 2;
    public static final int NAME_MAX_LENGTH = 50;
    public static final int EMAIL_MAX_LENGTH = 255;
    public static final int PHONE_MAX_LENGTH = 20;

    public static final int MIN_GUESTS = 1;
    public static final int MAX_GUESTS = 20;
    public static final int RESERVATION_DURATION_HOURS = 2;

    private AppConstraints() {}
}
