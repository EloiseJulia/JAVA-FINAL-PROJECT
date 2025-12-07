package com.restaurant.restaurant_api.model.embeddable;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Embeddable
public class OperatingHours {

    @Column(name = "open_time")
    private String openTime; // Format: "HH:mm" e.g., "09:00"

    @Column(name = "close_time")
    private String closeTime; // Format: "HH:mm" e.g., "22:00"

    @Column(name = "day_of_week")
    private String dayOfWeek; // Format: "MONDAY,TUESDAY,WEDNESDAY" or "MONDAY"

    public OperatingHours() {
    }

    public OperatingHours(String openTime, String closeTime, String dayOfWeek) {
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.dayOfWeek = dayOfWeek;
    }

    // ==================== GETTERS & SETTERS ====================

    public String getOpenTime() {
        return openTime;
    }

    public void setOpenTime(String openTime) {
        this.openTime = openTime;
    }

    public String getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(String closeTime) {
        this.closeTime = closeTime;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    // ==================== BUSINESS METHODS ====================

    /**
     * Check if restaurant is open on a specific day of week
     * 
     * @param day Day name (case-insensitive, e.g., "Monday", "monday", "MONDAY")
     * @return true if open on that day
     */
    public boolean isOpenOn(String day) {
        if (day == null || dayOfWeek == null || dayOfWeek.trim().isEmpty()) {
            return false;
        }

        // Convert input to uppercase for comparison
        String dayUpper = day.toUpperCase().trim();

        // Split dayOfWeek string by commas and check
        String[] daysArray = dayOfWeek.toUpperCase().split(",");
        for (String openDay : daysArray) {
            if (openDay.trim().equals(dayUpper)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Check if restaurant is open on a specific day (DayOfWeek enum version)
     * 
     * @param day DayOfWeek enum
     * @return true if open on that day
     */
    public boolean isOpenOn(DayOfWeek day) {
        if (day == null) {
            return false;
        }
        return isOpenOn(day.name());
    }

    /**
     * Check if a specific time is within operating hours on a given day
     * 
     * @param day        Day name (e.g., "Monday")
     * @param timeString Time string in HH:mm format (e.g., "18:30")
     * @return true if time is within operating hours
     */
    public boolean isWithinHours(String day, String timeString) {
        // First check if open on that day
        if (!isOpenOn(day)) {
            return false;
        }

        // Then check if time is within hours
        return isWithinHours(timeString);
    }

    /**
     * Check if a specific time is within operating hours (any day)
     * 
     * @param timeString Time string in HH:mm format
     * @return true if time is within operating hours
     */
    public boolean isWithinHours(String timeString) {
        if (openTime == null || closeTime == null || timeString == null) {
            return false;
        }

        try {
            LocalTime checkTime = parseTime(timeString);
            LocalTime open = parseTime(openTime);
            LocalTime close = parseTime(closeTime);

            return isTimeWithinRange(checkTime, open, close);
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * Check if a LocalTime is within operating hours
     * 
     * @param time LocalTime to check
     * @return true if time is within operating hours
     */
    public boolean isWithinHours(LocalTime time) {
        if (openTime == null || closeTime == null || time == null) {
            return false;
        }

        try {
            LocalTime open = parseTime(openTime);
            LocalTime close = parseTime(closeTime);

            return isTimeWithinRange(time, open, close);
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * Get all days as a Set for easier processing
     * 
     * @return Set of DayOfWeek enums
     */
    public Set<DayOfWeek> getDaysOpenAsSet() {
        Set<DayOfWeek> daysSet = new HashSet<>();

        if (dayOfWeek == null || dayOfWeek.trim().isEmpty()) {
            return daysSet;
        }

        String[] daysArray = dayOfWeek.toUpperCase().split(",");
        for (String dayStr : daysArray) {
            try {
                DayOfWeek day = DayOfWeek.valueOf(dayStr.trim());
                daysSet.add(day);
            } catch (IllegalArgumentException e) {
                // Skip invalid day names
            }
        }

        return daysSet;
    }

    /**
     * Get all days as string array
     * 
     * @return Array of day names
     */
    public String[] getDaysOpenAsArray() {
        if (dayOfWeek == null || dayOfWeek.trim().isEmpty()) {
            return new String[0];
        }

        return Arrays.stream(dayOfWeek.split(","))
                .map(String::trim)
                .toArray(String[]::new);
    }

    /**
     * Check if currently open (based on system time)
     * 
     * @return true if currently within operating hours
     */
    public boolean isCurrentlyOpen() {
        DayOfWeek today = DayOfWeek.from(java.time.LocalDate.now());
        if (!isOpenOn(today)) {
            return false;
        }

        LocalTime now = LocalTime.now();
        return isWithinHours(now);
    }

    /**
     * Validate operating hours format
     * 
     * @return true if times are valid HH:mm format and day names are valid
     */
    public boolean isValid() {
        // Check time formats
        try {
            if (openTime != null)
                parseTime(openTime);
            if (closeTime != null)
                parseTime(closeTime);
        } catch (DateTimeParseException e) {
            return false;
        }

        // Check day names
        if (dayOfWeek != null && !dayOfWeek.trim().isEmpty()) {
            String[] daysArray = dayOfWeek.split(",");
            for (String day : daysArray) {
                try {
                    DayOfWeek.valueOf(day.trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    return false;
                }
            }
        }

        return true;
    }

    // ==================== PRIVATE HELPER METHODS ====================

    /**
     * Parse time string to LocalTime
     */
    private LocalTime parseTime(String timeString) throws DateTimeParseException {
        return LocalTime.parse(timeString, DateTimeFormatter.ofPattern("HH:mm"));
    }

    /**
     * Check if time is within range (handles overnight hours)
     */
    private boolean isTimeWithinRange(LocalTime checkTime, LocalTime open, LocalTime close) {
        // Handle overnight hours (e.g., open 18:00, close 02:00)
        if (close.isBefore(open) || close.equals(open)) {
            // Closing time is next day or same time (24 hours)
            return !checkTime.isBefore(open) || !checkTime.isAfter(close);
        } else {
            // Normal hours
            return !checkTime.isBefore(open) && !checkTime.isAfter(close);
        }
    }

    /**
     * Format time for display
     */
    public String formatTimeRange() {
        if (openTime == null || closeTime == null) {
            return "";
        }

        try {
            LocalTime open = parseTime(openTime);
            LocalTime close = parseTime(closeTime);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a");
            return open.format(formatter) + " - " + close.format(formatter);
        } catch (DateTimeParseException e) {
            return openTime + " - " + closeTime;
        }
    }

    /**
     * Get formatted days string
     */
    public String getFormattedDays() {
        if (dayOfWeek == null || dayOfWeek.trim().isEmpty()) {
            return "";
        }

        String[] days = getDaysOpenAsArray();
        if (days.length == 7) {
            return "Every day";
        } else if (days.length == 2 &&
                Arrays.asList(days).contains("SATURDAY") &&
                Arrays.asList(days).contains("SUNDAY")) {
            return "Weekends";
        } else if (days.length == 5 &&
                Arrays.asList(days).contains("MONDAY") &&
                Arrays.asList(days).contains("TUESDAY") &&
                Arrays.asList(days).contains("WEDNESDAY") &&
                Arrays.asList(days).contains("THURSDAY") &&
                Arrays.asList(days).contains("FRIDAY")) {
            return "Weekdays";
        } else {
            return String.join(", ", days);
        }
    }

    // ==================== TO STRING ====================

    @Override
    public String toString() {
        return "OperatingHours{" +
                "openTime='" + openTime + '\'' +
                ", closeTime='" + closeTime + '\'' +
                ", dayOfWeek='" + dayOfWeek + '\'' +
                '}';
    }
}