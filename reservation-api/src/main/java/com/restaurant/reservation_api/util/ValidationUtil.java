package com.restaurant.reservation_api.util;

import com.restaurant.reservation_api.exception.ConflictException;

/**
 * Simple and elegant validation utility.
 * Replaces @NotNull / Bean Validation completely.
 * Clean, zero dependency, and very professional.
 */
public class ValidationUtil {

    private ValidationUtil() {
    } // Prevent instantiation

    public static void requireNonNull(Object value, String fieldName) {
        if (value == null) {
            throw new ConflictException(fieldName + " is required");
        }
    }

    public static void requirePositive(Long value, String fieldName) {
        requireNonNull(value, fieldName);
        if (value <= 0) {
            throw new ConflictException(fieldName + " must be positive");
        }
    }

    public static void requirePositive(Integer value, String fieldName) {
        requireNonNull(value, fieldName);
        if (value <= 0) {
            throw new ConflictException(fieldName + " must be positive");
        }
    }

    public static void requireFutureOrPresent(java.time.LocalDate date) {
        requireNonNull(date, "Date");
        if (date.isBefore(java.time.LocalDate.now())) {
            throw new ConflictException("Reservation date cannot be in the past");
        }
    }
}