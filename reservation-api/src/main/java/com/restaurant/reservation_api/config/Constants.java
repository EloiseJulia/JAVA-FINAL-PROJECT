package com.restaurant.reservation_api.config;

/**
 * Application-wide constants for reservation system configuration.
 * Note: Some validation annotations cannot use these constants directly
 * (Java annotations require compile-time constants), but their values
 * should match these constants for consistency.
 */
public final class Constants {
    /** Duration of each reservation slot in hours */
    public static final int RESERVATION_SLOT_DURATION_HOURS = 2;
    /** Minimum rating value for reviews */
    public static final int MIN_RATING = 1;
    /** Maximum rating value for reviews */
    public static final int MAX_RATING = 5;
    /** JWT token expiration time in milliseconds (24 hours) */
    public static final long JWT_EXPIRATION_MS = 86400000;

    /** Bearer token prefix for JWT authentication */
    public static final String BEARER_PREFIX = "Bearer ";
    /** Maximum number of time slots to generate (safety limit) */
    public static final int MAX_TIME_SLOTS = 100;
    /** Minimum number of guests for availability check */
    public static final int MIN_GUESTS_FOR_AVAILABILITY_CHECK = 1;
    /** Default average rating when no reviews exist */
    public static final double DEFAULT_AVERAGE_RATING = 0.0;
    /** Days to add for calculating end date range */
    public static final int DAYS_TO_ADD_FOR_END_DATE = 1;

    /** Minimum capacity for tables */
    public static final int MIN_CAPACITY = 1;
    /** Minimum number of guests for reservations */
    public static final int MIN_GUESTS = 1;

    /** Minimum username length */
    public static final int MIN_USERNAME_LENGTH = 3;
    /** Maximum username length */
    public static final int MAX_USERNAME_LENGTH = 50;
    /** Minimum password length */
    public static final int MIN_PASSWORD_LENGTH = 6;

    /** Minimum phone number length */
    public static final int MIN_PHONE_LENGTH = 10;
    /** Maximum phone number length */
    public static final int MAX_PHONE_LENGTH = 15;
    /** Phone number validation pattern */
    public static final String PHONE_PATTERN = "^\\+?[0-9]{" + MIN_PHONE_LENGTH + "," + MAX_PHONE_LENGTH + "}$";

    private Constants() {
    }
}


