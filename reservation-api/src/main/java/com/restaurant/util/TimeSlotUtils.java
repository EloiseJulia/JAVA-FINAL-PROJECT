package com.restaurant.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class TimeSlotUtils {

    public static boolean isOverlapping(
            LocalDate date1, LocalTime time1,
            LocalDate date2, LocalTime time2,
            int durationMinutes) {

        LocalDateTime start1 = LocalDateTime.of(date1, time1);
        LocalDateTime end1 = start1.plusMinutes(durationMinutes);

        LocalDateTime start2 = LocalDateTime.of(date2, time2);
        LocalDateTime end2 = start2.plusMinutes(durationMinutes);

        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    private TimeSlotUtils() {
        throw new UnsupportedOperationException("Utility class");
    }
}