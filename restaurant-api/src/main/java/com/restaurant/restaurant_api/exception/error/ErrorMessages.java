package com.restaurant.restaurant_api.exception.error;

/**
 * Centralized error messages for the application
 */
public final class ErrorMessages {

    // ========== RESOURCE NOT FOUND MESSAGES ==========

    public static final String RESTAURANT_NOT_FOUND = "Restaurant not found with ID: %d";
    public static final String RESTAURANT_NOT_FOUND_BY_NAME = "Restaurant not found with name: %s";

    public static final String TABLE_NOT_FOUND = "Table not found with ID: %d";
    public static final String TABLE_NOT_FOUND_BY_NUMBER = "Table not found with number: %d in restaurant ID: %d";

    public static final String CUSTOMER_NOT_FOUND = "Customer not found with ID: %d";
    public static final String CUSTOMER_NOT_FOUND_BY_EMAIL = "Customer not found with email: %s";

    public static final String RESERVATION_NOT_FOUND = "Reservation not found with ID: %d";

    public static final String REVIEW_NOT_FOUND = "Review not found with ID: %d";

    public static final String USER_NOT_FOUND = "User not found with ID: %d";
    public static final String USER_NOT_FOUND_BY_USERNAME = "User not found with username: %s";

    // ========== VALIDATION MESSAGES ==========

    // Restaurant validation
    public static final String RESTAURANT_NAME_REQUIRED = "Restaurant name is required";
    public static final String RESTAURANT_ADDRESS_REQUIRED = "Restaurant address is required";
    public static final String RESTAURANT_PHONE_REQUIRED = "Restaurant phone number is required";
    public static final String RESTAURANT_OPERATING_HOURS_REQUIRED = "Operating hours are required";
    public static final String INVALID_EMAIL_FORMAT = "Invalid email format: %s";

    // Table validation
    public static final String TABLE_NUMBER_POSITIVE = "Table number must be positive";
    public static final String TABLE_CAPACITY_RANGE = "Table capacity must be between 1 and 20";

    // Customer validation
    public static final String FIRST_NAME_REQUIRED = "First name is required";
    public static final String FIRST_NAME_TOO_LONG = "First name cannot exceed 50 characters";
    public static final String LAST_NAME_REQUIRED = "Last name is required";
    public static final String LAST_NAME_TOO_LONG = "Last name cannot exceed 50 characters";
    public static final String EMAIL_REQUIRED = "Email is required";
    public static final String EMAIL_TOO_LONG = "Email cannot exceed 100 characters";
    public static final String INVALID_PHONE_FORMAT = "Phone number must be 10-15 digits, optionally starting with +";

    // Reservation validation
    public static final String GUESTS_COUNT_RANGE = "Number of guests must be between 1 and 20";
    public static final String CAPACITY_EXCEEDED = "Table capacity is %d, but requested %d guests";
    public static final String PAST_RESERVATION = "Cannot make reservations in the past";
    public static final String INVALID_TIME_SLOT = "Reservation time must be in 30-minute intervals";
    public static final String ADVANCE_BOOKING_EXCEEDED = "Reservations can only be made up to %d days in advance";
    public static final String RESERVATION_DATE_REQUIRED = "Reservation date is required";
    public static final String RESERVATION_TIME_REQUIRED = "Reservation time is required";

    // ========== BUSINESS RULE MESSAGES ==========

    // Restaurant business rules
    public static final String RESTAURANT_CLOSED = "Restaurant is closed on %s";
    public static final String OUTSIDE_OPERATING_HOURS = "Reservation time must be within restaurant operating hours";

    // Reservation business rules
    public static final String DOUBLE_BOOKING = "Table is already booked for the selected time slot";
    public static final String CANNOT_BOOK_IN_PAST = "Cannot book in the past";
    public static final String ONLY_PENDING_CAN_CONFIRM = "Only PENDING reservations can be confirmed";
    public static final String RESERVATION_CANNOT_BE_CANCELLED = "Reservation cannot be cancelled. Current status: %s";
    public static final String CANNOT_DELETE_WITH_ACTIVE_RESERVATIONS = "Cannot delete %s with active reservations";

    // Customer business rules
    public static final String DUPLICATE_EMAIL = "Email '%s' is already registered";

    // Review business rules
    public static final String REVIEW_NOT_ALLOWED = "Only customers who completed a reservation can leave a review";
    public static final String DUPLICATE_REVIEW = "You have already reviewed this restaurant";
    public static final String RATING_OUT_OF_RANGE = "Rating must be between 1 and 5";

    // Authentication business rules
    public static final String INVALID_CREDENTIALS = "Invalid email or password";
    public static final String TOKEN_EXPIRED = "Authentication token has expired";
    public static final String INVALID_TOKEN = "Invalid authentication token";
    public static final String INSUFFICIENT_PERMISSIONS = "Insufficient permissions to access this resource";
    public static final String ROLE_REQUIRED = "Role '%s' is required to access this resource";

    // ========== DATABASE ERROR MESSAGES ==========

    public static final String DATA_INTEGRITY_VIOLATION = "Database integrity constraint violation";
    public static final String DUPLICATE_ENTRY = "Duplicate entry detected";
    public static final String FOREIGN_KEY_VIOLATION = "Referenced resource does not exist";

    // ========== CLIENT ERROR MESSAGES ==========

    public static final String MALFORMED_JSON = "Malformed JSON request";
    public static final String INVALID_DATE_FORMAT = "Invalid date/time format";
    public static final String METHOD_NOT_SUPPORTED = "Method %s is not supported for this endpoint";
    public static final String UNSUPPORTED_MEDIA_TYPE = "Unsupported media type";
    public static final String MISSING_PARAMETER = "Required parameter '%s' is missing";
    public static final String TYPE_MISMATCH = "Parameter '%s' should be of type %s";
    public static final String ENDPOINT_NOT_FOUND = "Endpoint %s %s not found";

    private ErrorMessages() {
        // Prevent instantiation
    }
}