package com.restaurant.restaurant_api.util;

import java.time.LocalDateTime;

public class TimeSlotHelper {
    public static LocalDateTime roundDownToNearestHour(LocalDateTime dt, int hours) {
        int hour = dt.getHour();
        int roundedHour = (hour / hours) * hours;
        return dt.withHour(roundedHour).withMinute(0).withSecond(0).withNano(0);
    }
}