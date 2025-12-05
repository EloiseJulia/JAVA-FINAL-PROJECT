package com.restaurant.reservation_api.utils;

import java.time.LocalTime;

import jakarta.persistence.EntityNotFoundException;

public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static void validateBusinessHours(LocalTime openingTime,
            LocalTime closingTime,
            LocalTime targetTime) {
        if (targetTime.isBefore(openingTime) || targetTime.isAfter(closingTime)) {
            throw new EntityNotFoundException(
                    String.format("Target time must be within business hours %s - %s (chosen: %s)",
                            openingTime, closingTime, targetTime));
        }
    }

    public static void validateBusinessHours(LocalTime openingTime,
            LocalTime closingTime,
            LocalTime startTime,
            int durationMinutes) {
        LocalTime endTime = startTime.plusMinutes(durationMinutes);

        if (startTime.isBefore(openingTime) || endTime.isAfter(closingTime)) {
            throw new EntityNotFoundException(
                    String.format("Reservation must be within business hours %s - %s (chosen: %s - %s)",
                            openingTime, closingTime, startTime, endTime));
        }
    }

    public static boolean isTimeOverlapping(LocalTime target,
            LocalTime start,
            int durationMinutes) {
        LocalTime end = start.plusMinutes(durationMinutes);
        return !target.isBefore(start) && target.isBefore(end);
    }
}
