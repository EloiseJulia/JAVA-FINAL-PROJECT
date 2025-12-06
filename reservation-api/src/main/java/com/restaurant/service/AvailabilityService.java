package com.restaurant.service;

import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.AvailabilityResponse.TimeSlotAvailability;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Reservation;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for checking restaurant availability.
 */
@Service
@Transactional(readOnly = true)
public class AvailabilityService {

    private static final int SLOT_DURATION_HOURS = Reservation.SLOT_DURATION_HOURS;
    
    private final RestaurantService restaurantService;
    private final RestaurantTableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    public AvailabilityService(RestaurantService restaurantService,
                              RestaurantTableRepository tableRepository,
                              ReservationRepository reservationRepository) {
        this.restaurantService = restaurantService;
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Get available time slots and tables for a restaurant on a specific date.
     */
    public AvailabilityResponse getAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);
        
        // Validate date is not in the past
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException("Cannot check availability for past dates");
        }
        
        List<RestaurantTable> allTables = tableRepository.findByRestaurantId(restaurantId);
        List<TimeSlotAvailability> availableSlots = calculateAvailableSlots(restaurant, allTables, date);
        
        AvailabilityResponse response = new AvailabilityResponse();
        response.setRestaurantId(restaurantId);
        response.setRestaurantName(restaurant.getName());
        response.setDate(date);
        response.setAvailableSlots(availableSlots);
        
        return response;
    }

    /**
     * Get available time slots and tables for a specific party size.
     */
    public AvailabilityResponse getAvailabilityForPartySize(Long restaurantId, LocalDate date, int partySize) {
        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);
        
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException("Cannot check availability for past dates");
        }
        
        // Get only tables that can accommodate the party size
        List<RestaurantTable> suitableTables = tableRepository
                .findByRestaurantIdAndCapacityGreaterThanEqual(restaurantId, partySize);
        
        List<TimeSlotAvailability> availableSlots = calculateAvailableSlots(restaurant, suitableTables, date);
        
        AvailabilityResponse response = new AvailabilityResponse();
        response.setRestaurantId(restaurantId);
        response.setRestaurantName(restaurant.getName());
        response.setDate(date);
        response.setAvailableSlots(availableSlots);
        
        return response;
    }

    /**
     * Calculate available time slots for the given tables and date.
     */
    private List<TimeSlotAvailability> calculateAvailableSlots(
            Restaurant restaurant,
            List<RestaurantTable> tables,
            LocalDate date) {
        
        List<TimeSlotAvailability> slots = new ArrayList<>();
        List<LocalTime> timeSlots = generateTimeSlots(restaurant);
        
        for (LocalTime slotStart : timeSlots) {
            LocalTime slotEnd = slotStart.plusHours(SLOT_DURATION_HOURS);
            
            // Skip slots that are in the past (for today)
            if (date.equals(LocalDate.now()) && slotStart.isBefore(LocalTime.now())) {
                continue;
            }
            
            List<TableResponse> availableTables = findAvailableTablesForSlot(tables, date, slotStart);
            
            if (!availableTables.isEmpty()) {
                slots.add(new TimeSlotAvailability(slotStart, slotEnd, availableTables));
            }
        }
        
        return slots;
    }

    /**
     * Generate time slots based on restaurant opening hours.
     */
    private List<LocalTime> generateTimeSlots(Restaurant restaurant) {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime current = restaurant.getOpeningTime();
        LocalTime closing = restaurant.getClosingTime();
        
        // Generate slots until we can't fit another full slot before closing
        while (current.plusHours(SLOT_DURATION_HOURS).compareTo(closing) <= 0) {
            slots.add(current);
            current = current.plusHours(SLOT_DURATION_HOURS);
        }
        
        return slots;
    }

    /**
     * Find tables that are available for a specific time slot.
     */
    private List<TableResponse> findAvailableTablesForSlot(
            List<RestaurantTable> tables,
            LocalDate date,
            LocalTime slotStart) {
        
        // Get all booked table IDs for this slot
        Set<Long> bookedTableIds = tables.stream()
                .filter(table -> isTableBooked(table.getId(), date, slotStart))
                .map(RestaurantTable::getId)
                .collect(Collectors.toSet());
        
        // Return tables that are not booked
        return tables.stream()
                .filter(table -> !bookedTableIds.contains(table.getId()))
                .map(TableResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Check if a table is booked for a specific time slot.
     */
    private boolean isTableBooked(Long tableId, LocalDate date, LocalTime time) {
        return reservationRepository.existsActiveReservation(tableId, date, time);
    }
}
