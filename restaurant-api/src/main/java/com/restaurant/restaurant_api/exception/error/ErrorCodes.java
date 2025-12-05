package com.restaurant.restaurant_api.exception.error;

/**
 * Centralized error codes for the application
 * All error codes used in exceptions should be defined here
 */
public final class ErrorCodes {

    // ========== BUSINESS ERRORS (4xx) ==========

    // Generic business errors
    public static final String BUSINESS_ERROR = "BUSINESS_ERROR";

    // Validation errors
    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String CONSTRAINT_VIOLATION = "CONSTRAINT_VIOLATION";

    // Resource errors
    public static final String RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND";

    // Conflict errors
    public static final String CONFLICT_ERROR = "CONFLICT_ERROR";
    public static final String DOUBLE_BOOKING = "DOUBLE_BOOKING";
    public static final String DUPLICATE_ENTRY = "DUPLICATE_ENTRY";
    public static final String FOREIGN_KEY_VIOLATION = "FOREIGN_KEY_VIOLATION";

    // Authentication/Authorization errors
    public static final String UNAUTHORIZED = "UNAUTHORIZED";
    public static final String INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
    public static final String TOKEN_EXPIRED = "TOKEN_EXPIRED";
    public static final String INVALID_TOKEN = "INVALID_TOKEN";
    public static final String FORBIDDEN = "FORBIDDEN";
    public static final String INSUFFICIENT_PERMISSIONS = "INSUFFICIENT_PERMISSIONS";

    // Business rule violations - Restaurant
    public static final String RESTAURANT_CLOSED = "RESTAURANT_CLOSED";
    public static final String OUTSIDE_OPERATING_HOURS = "OUTSIDE_OPERATING_HOURS";

    // Business rule violations - Reservation
    public static final String CAPACITY_EXCEEDED = "CAPACITY_EXCEEDED";
    public static final String PAST_RESERVATION = "PAST_RESERVATION";
    public static final String INVALID_TIME_SLOT = "INVALID_TIME_SLOT";
    public static final String INVALID_RESERVATION_STATUS = "INVALID_RESERVATION_STATUS";
    public static final String RESERVATION_CANNOT_BE_CANCELLED = "RESERVATION_CANNOT_BE_CANCELLED";
    public static final String ADVANCE_BOOKING_EXCEEDED = "ADVANCE_BOOKING_EXCEEDED";

    // Business rule violations - Customer
    public static final String INVALID_EMAIL_FORMAT = "INVALID_EMAIL_FORMAT";
    public static final String INVALID_PHONE_FORMAT = "INVALID_PHONE_FORMAT";

    // Business rule violations - Review
    public static final String REVIEW_NOT_ALLOWED = "REVIEW_NOT_ALLOWED";
    public static final String DUPLICATE_REVIEW = "DUPLICATE_REVIEW";
    public static final String RATING_OUT_OF_RANGE = "RATING_OUT_OF_RANGE";

    // ========== TECHNICAL ERRORS (5xx) ==========

    public static final String INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR";
    public static final String DATABASE_ERROR = "DATABASE_ERROR";
    public static final String DATA_INTEGRITY_VIOLATION = "DATA_INTEGRITY_VIOLATION";
    public static final String SERVICE_UNAVAILABLE = "SERVICE_UNAVAILABLE";

    // ========== CLIENT ERRORS ==========

    public static final String MALFORMED_REQUEST = "MALFORMED_REQUEST";
    public static final String MALFORMED_JSON = "MALFORMED_JSON";
    public static final String INVALID_FORMAT = "INVALID_FORMAT";
    public static final String MISSING_PARAMETER = "MISSING_PARAMETER";
    public static final String TYPE_MISMATCH = "TYPE_MISMATCH";
    public static final String METHOD_NOT_ALLOWED = "METHOD_NOT_ALLOWED";
    public static final String UNSUPPORTED_MEDIA_TYPE = "UNSUPPORTED_MEDIA_TYPE";
    public static final String ENDPOINT_NOT_FOUND = "ENDPOINT_NOT_FOUND";

    private ErrorCodes() {
        // Prevent instantiation - utility class
    }
}