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

    }
    
    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : "";
    }
    
    public static String formatTime(LocalTime time) {
        return time != null ? time.format(TIME_FORMATTER) : "";
    }
    
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATE_TIME_FORMATTER) : "";
    }
    
    public static LocalDate parseDate(String dateString) {
        return LocalDate.parse(dateString, DATE_FORMATTER);
    }
    
    public static LocalTime parseTime(String timeString) {
        return LocalTime.parse(timeString, TIME_FORMATTER);
    }
    
    public static boolean isPastReservation(LocalDate date, LocalTime time) {
        LocalDateTime reservationDateTime = LocalDateTime.of(date, time);
        return reservationDateTime.isBefore(LocalDateTime.now());
    }
    
    public static boolean isWithinTimeRange(LocalTime time, 
                                            LocalTime start, 
                                            LocalTime end) {
        return !time.isBefore(start) && !time.isAfter(end);
    }
    

    public static boolean isTimeSlotWithinHours(LocalTime startTime,
                                               int durationMinutes,
                                               LocalTime openingTime,
                                               LocalTime closingTime) {
        LocalTime endTime = startTime.plusMinutes(durationMinutes);
        
        boolean startsWithinHours = !startTime.isBefore(openingTime) && 
                                   !startTime.isAfter(closingTime);
        boolean endsWithinHours = !endTime.isBefore(openingTime) && 
                                 !endTime.isAfter(closingTime);
        boolean endsBeforeClosing = endTime.isBefore(closingTime) || 
                                   endTime.equals(closingTime);
        
        return startsWithinHours && endsWithinHours && endsBeforeClosing;
    }
    
    public static boolean isReservationOverlapping(LocalTime newStartTime,
                                                   LocalTime existingStartTime,
                                                   int reservationDuration,
                                                   int bufferMinutes) {
        LocalTime newStartWithBuffer = newStartTime.minusMinutes(bufferMinutes);
        LocalTime newEndWithBuffer = newStartTime.plusMinutes(reservationDuration + bufferMinutes);
        
        LocalTime existingStartWithBuffer = existingStartTime.minusMinutes(bufferMinutes);
        LocalTime existingEndWithBuffer = existingStartTime.plusMinutes(reservationDuration + bufferMinutes);
        
        return (newStartWithBuffer.isBefore(existingEndWithBuffer) && 
                newEndWithBuffer.isAfter(existingStartWithBuffer));
    }
}