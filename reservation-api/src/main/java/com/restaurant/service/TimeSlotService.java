package com.restaurant.service;

import com.restaurant.model.Restaurant;
import com.restaurant.model.TableEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger logger = LoggerFactory.getLogger(TimeSlotService.class);
    private static final int SLOT_DURATION_MINUTES = 30; // 30-minute time slots
    private static final int MEAL_DURATION_HOURS = 2; // Standard 2-hour meal duration

    /**
     * Generate all possible time slots for a restaurant based on opening hours.
     */
    public List<LocalTime> generateAllTimeSlots(Restaurant restaurant) {
        List<LocalTime> allSlots = new ArrayList<>();

        if (restaurant.getOpeningTime() == null || restaurant.getClosingTime() == null) {
            logger.warn("Restaurant {} has null opening or closing time", restaurant.getId());
            return allSlots;
        }

        LocalTime currentTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();

        // Generate slots from opening to closing time, leaving 2 hours for meal
        while (!currentTime.plusHours(MEAL_DURATION_HOURS).isAfter(closingTime)) {
            allSlots.add(currentTime);
            currentTime = currentTime.plusMinutes(SLOT_DURATION_MINUTES);

            // Prevent infinite loops
            if (allSlots.size() > 50) {
                logger.error("Too many time slots generated, breaking loop");
                break;
            }
        }

        logger.debug("Generated {} time slots for restaurant {}", allSlots.size(), restaurant.getId());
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

        logger.info("Checking availability for restaurant {}, date {}, party size {}",
                restaurant.getId(), date, partySize);

        // If no table or timeslot, return empty
        if (allSlots.isEmpty()) {
            logger.warn("No time slots generated for restaurant {}", restaurant.getId());
            return availableSlots;
        }

        // For each time slot, check if there's any table available
        for (LocalTime slotTime : allSlots) {
            LocalDateTime slotDateTime = LocalDateTime.of(date, slotTime);

            // Use the existing checkAvailability method from ReservationService
            List<TableEntity> availableTables = reservationService.checkAvailability(
                    restaurant.getId(), slotDateTime, partySize);

            if (!availableTables.isEmpty()) {
                availableSlots.add(slotTime);
                logger.debug("Slot {} is available ({} tables)", slotTime, availableTables.size());
            }
        }

        logger.info("Found {} available time slots", availableSlots.size());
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
        return MEAL_DURATION_HOURS * 60;
    }
}