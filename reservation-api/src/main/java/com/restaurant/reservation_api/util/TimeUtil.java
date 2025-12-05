package com.restaurant.reservation_api.util;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class TimeUtil {
    
    private static final DateTimeFormatter DATE_FORMATTER = 
        DateTimeFormatter.ofPattern(Constants.DATE_FORMAT);
    private static final DateTimeFormatter TIME_FORMATTER = 
        DateTimeFormatter.ofPattern(Constants.TIME_FORMAT);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = 
        DateTimeFormatter.ofPattern(Constants.DATE_TIME_FORMAT);
    
    private TimeUtil() {
        // 防止实例化
    }
    
    public static String formatDate(LocalDate date) {
        return date.format(DATE_FORMATTER);
    }
    
    public static String formatTime(LocalTime time) {
        return time.format(TIME_FORMATTER);
    }
    
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DATE_TIME_FORMATTER);
    }
    
    public static LocalDate parseDate(String dateString) {
        return LocalDate.parse(dateString, DATE_FORMATTER);
    }
    
    public static LocalTime parseTime(String timeString) {
        return LocalTime.parse(timeString, TIME_FORMATTER);
    }
    
    public static boolean isWithinTimeRange(LocalTime time, 
                                            LocalTime start, 
                                            LocalTime end) {
        return !time.isBefore(start) && !time.isAfter(end);
    }
    
    public static boolean isTimeSlotAvailable(LocalTime requestedTime,
                                              LocalTime startTime,
                                              int durationMinutes) {
        LocalTime endTime = startTime.plusMinutes(durationMinutes);
        return requestedTime.isAfter(startTime) && 
               requestedTime.isBefore(endTime);
    }
    
    public static boolean isPastReservation(LocalDate date, LocalTime time) {
        LocalDateTime reservationDateTime = LocalDateTime.of(date, time);
        return reservationDateTime.isBefore(LocalDateTime.now());
    }

    public static boolean isTimeSlotOverlapping(
    LocalTime time1, LocalTime time2, int durationMinutes) {
    LocalTime end1 = time1.plusMinutes(durationMinutes);
    LocalTime end2 = time2.plusMinutes(durationMinutes);
    return !time1.isAfter(end2) && !time2.isAfter(end1);
    }
}