package com.restaurant.reservation_api.utils;

import java.time.LocalTime;

public final class TimeRangeUtil {

    private TimeRangeUtil() {
    }

    public static boolean isBetween(LocalTime point, LocalTime start, LocalTime end) {
        return !point.isBefore(start) && point.isBefore(end);
    }

    public static boolean isFullyWithin(LocalTime newStart, LocalTime newEnd,
            LocalTime existStart, LocalTime existEnd) {
        return !newStart.isBefore(existStart) && !newEnd.isAfter(existEnd);
    }
}
