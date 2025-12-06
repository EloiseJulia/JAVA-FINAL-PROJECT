package com.restaurant.service;

import com.restaurant.model.Restaurant;
import com.restaurant.model.TableEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing time slots and availability.
 */
@Service
public class TimeSlotService {
    private static final int SLOT_DURATION_MINUTES = 30; // 30-minute time slots
    private static final int MEAL_DURATION_HOURS = 2; // Standard 2-hour meal duration

    /**
     * Generate available time slots for a restaurant on a given date.
     */
    public List<LocalTime> generateAvailableTimeSlots(Restaurant restaurant, LocalDate date, int partySize) {
        List<LocalTime> availableSlots = new ArrayList<>();

        LocalTime currentTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();

        // Generate slots from opening to closing time
        while (currentTime.plusHours(MEAL_DURATION_HOURS).isBefore(closingTime) ||
                currentTime.plusHours(MEAL_DURATION_HOURS).equals(closingTime)) {
            availableSlots.add(currentTime);
            currentTime = currentTime.plusMinutes(SLOT_DURATION_MINUTES);
        }

        return availableSlots;
    }

    /**
     * Check if a table is available for a given time slot.
     */
    public boolean isTableAvailable(TableEntity table, LocalDateTime reservationTime,
            ReservationService reservationService) {
        // Check if there are any active reservations for this table at this time
        final int MEAL_DURATION_MINUTES = MEAL_DURATION_HOURS * 60;
        LocalDateTime start = reservationTime.minusMinutes(MEAL_DURATION_MINUTES - 1);
        LocalDateTime end = reservationTime.plusMinutes(MEAL_DURATION_MINUTES - 1);

        // This would need access to reservation repository
        // For now, we'll rely on the existing conflict check in ReservationService
        return true; // Placeholder - actual implementation would query reservations
    }

    /**
     * Calculate end time based on reservation time.
     */
    public LocalDateTime calculateEndTime(LocalDateTime startTime) {
        return startTime.plusHours(MEAL_DURATION_HOURS);
    }
}
