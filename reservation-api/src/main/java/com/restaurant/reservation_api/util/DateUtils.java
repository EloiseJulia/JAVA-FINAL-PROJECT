package com.restaurant.reservation_api.util;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class DateUtils {
    public static final int RESERVATION_SLOT_DURATION_HOURS = 2;

    public static List<String> generateTimeSlots(LocalTime openingTime, LocalTime closingTime) {
        List<String> slots = new ArrayList<>();
        LocalTime currentTime = openingTime;

        while (currentTime.plusHours(RESERVATION_SLOT_DURATION_HOURS).isBefore(closingTime) ||
                currentTime.plusHours(RESERVATION_SLOT_DURATION_HOURS).equals(closingTime)) {
            slots.add(currentTime.toString());
            currentTime = currentTime.plusHours(RESERVATION_SLOT_DURATION_HOURS);
        }

        return slots;
    }

    public static LocalDateTime getReservationEndTime(LocalDateTime startTime) {
        return startTime.plusHours(RESERVATION_SLOT_DURATION_HOURS);
    }

    public static boolean isWithinOperatingHours(LocalDateTime reservationTime, LocalTime openingTime,
            LocalTime closingTime) {
        LocalTime time = reservationTime.toLocalTime();
        LocalTime endTime = getReservationEndTime(reservationTime).toLocalTime();
        return !time.isBefore(openingTime) && !endTime.isAfter(closingTime);
    }

    public static boolean isValidTimeSlot(LocalDateTime reservationTime, LocalTime openingTime, LocalTime closingTime) {
        List<String> validSlots = generateTimeSlots(openingTime, closingTime);
        return validSlots.contains(reservationTime.toLocalTime().toString());
    }
}
