package com.restaurant.service.util;

import java.time.LocalTime;

public final class TimeSlotUtils {

    private TimeSlotUtils() {
    }

    public static boolean overlaps(
            LocalTime start,
            LocalTime end,
            LocalTime otherStart,
            LocalTime otherEnd
    ) {
        return start.isBefore(otherEnd) && end.isAfter(otherStart);
    }
}






