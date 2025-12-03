package com.restaurant.util;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class TimeSlotUtils {

    public static final int DINING_DURATION_MINUTES = 120;
    public static final int HALF_SLOT_DURATION_MINUTES = 60;

    private TimeSlotUtils() {
    }

    public static boolean isWithinOperatingHours(LocalDateTime requestTime, LocalTime open, LocalTime close) {
        LocalTime time = requestTime.toLocalTime();
        LocalTime endTime = time.plusMinutes(DINING_DURATION_MINUTES);

        return !time.isBefore(open) && !endTime.isAfter(close);
    }

    public static boolean isOverlap(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2,
            LocalDateTime end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }
}