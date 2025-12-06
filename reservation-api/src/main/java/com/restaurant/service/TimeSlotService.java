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
    private static final int MINUTES_IN_HOUR = 60;

    /**
     * Generate all possible time slots for a restaurant based on opening hours.
     */
    public List<LocalTime> generateAllTimeSlots(Restaurant restaurant) {
        List<LocalTime> allSlots = new ArrayList<>();

        LocalTime currentTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();

        // Generate slots from opening to closing time
        while (currentTime.plusHours(MEAL_DURATION_HOURS).isBefore(closingTime) ||
                currentTime.plusHours(MEAL_DURATION_HOURS).equals(closingTime)) {
            allSlots.add(currentTime);
            currentTime = currentTime.plusMinutes(SLOT_DURATION_MINUTES);
        }

        return allSlots;
    }

    /**
     * Generate available time slots for a specific date and party size.
     */
    public List<LocalTime> generateAvailableTimeSlots(Restaurant restaurant,
            LocalDate date,
            int partySize,
            ReservationService reservationService) {
        List<LocalTime> allSlots = generateAllTimeSlots(restaurant);
        List<LocalTime> availableSlots = new ArrayList<>();

        // For each time slot, check if there's any table available
        for (LocalTime slotTime : allSlots) {
            LocalDateTime slotDateTime = LocalDateTime.of(date, slotTime);

            // Use the existing checkAvailability method from ReservationService
            List<TableEntity> availableTables = reservationService.checkAvailability(
                    restaurant.getId(), slotDateTime, partySize);

            if (!availableTables.isEmpty()) {
                availableSlots.add(slotTime);
            }
        }

        return availableSlots;
    }

    /**
     * Get the next available time slot for immediate booking.
     */
    public LocalTime getNextAvailableSlot(Restaurant restaurant,
            LocalDate date,
            int partySize,
            ReservationService reservationService) {
        List<LocalTime> availableSlots = generateAvailableTimeSlots(
                restaurant, date, partySize, reservationService);

        if (availableSlots.isEmpty()) {
            return null;
        }

        // Return the earliest available slot
        return availableSlots.get(0);
    }

    /**
     * Check if a specific time slot is available.
     */
    public boolean isTimeSlotAvailable(Restaurant restaurant,
            LocalDateTime requestedTime,
            int partySize,
            ReservationService reservationService) {
        List<TableEntity> availableTables = reservationService.checkAvailability(
                restaurant.getId(), requestedTime, partySize);

        return !availableTables.isEmpty();
    }

    /**
     * Calculate the end time of a reservation based on start time.
     */
    public LocalDateTime calculateEndTime(LocalDateTime startTime) {
        return startTime.plusHours(MEAL_DURATION_HOURS);
    }

    /**
     * Get the duration of a meal in minutes.
     */
    public int getMealDurationMinutes() {
        return MEAL_DURATION_HOURS * MINUTES_IN_HOUR;
    }
}
