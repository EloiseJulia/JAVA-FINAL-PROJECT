package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AvailabilityService {
    
    private final RestaurantTableRepository tableRepository;
    private final ReservationService reservationService;
    
    @Autowired
    public AvailabilityService(RestaurantTableRepository tableRepository,
                             ReservationService reservationService) {
        this.tableRepository = tableRepository;
        this.reservationService = reservationService;
    }
    
    public List<RestaurantTable> findAvailableTables(Long restaurantId, 
                                                    LocalDateTime startTime, 
                                                    LocalDateTime endTime,
                                                    Integer numberOfGuests) {
        // Get all tables for the restaurant that meet capacity requirements
        List<RestaurantTable> suitableTables = tableRepository
                .findByRestaurantIdAndCapacityGreaterThanEqual(restaurantId, numberOfGuests);
        
        // Filter tables that are available during the requested time
        return suitableTables.stream()
                .filter(table -> reservationService.isTableAvailable(table.getId(), startTime, endTime))
                .collect(Collectors.toList());
    }
    
    public List<LocalDateTime> getAvailableTimeSlots(Long restaurantId, 
                                                    LocalDateTime date, 
                                                    Integer numberOfGuests,
                                                    Integer duration) {
        // Get restaurant opening and closing times for the specific date
        // This would require getting the restaurant and its operating hours
        // For now, we'll assume standard operating hours (e.g., 12:00-22:00)
        
        LocalTime openingTime = LocalTime.of(12, 0); // Default opening time
        LocalTime closingTime = LocalTime.of(22, 0); // Default closing time
        
        // Generate time slots (every 30 minutes)
        List<LocalDateTime> timeSlots = generateTimeSlots(date, openingTime, closingTime, duration);
        
        // Filter available time slots
        return timeSlots.stream()
                .filter(slot -> {
                    LocalDateTime slotEnd = slot.plusMinutes(duration);
                    List<RestaurantTable> availableTables = findAvailableTables(
                        restaurantId, slot, slotEnd, numberOfGuests);
                    return !availableTables.isEmpty();
                })
                .collect(Collectors.toList());
    }
    
    public boolean isRestaurantAvailable(Long restaurantId, 
                                        LocalDateTime startTime, 
                                        LocalDateTime endTime,
                                        Integer numberOfGuests) {
        List<RestaurantTable> availableTables = findAvailableTables(restaurantId, startTime, endTime, numberOfGuests);
        return !availableTables.isEmpty();
    }
    
    public RestaurantTable suggestBestTable(Long restaurantId,
                                           LocalDateTime startTime,
                                           LocalDateTime endTime,
                                           Integer numberOfGuests) {
        List<RestaurantTable> availableTables = findAvailableTables(restaurantId, startTime, endTime, numberOfGuests);
        
        if (availableTables.isEmpty()) {
            return null;
        }
        
        // Simple heuristic: choose the table with capacity closest to the number of guests
        return availableTables.stream()
                .min((t1, t2) -> {
                    int diff1 = Math.abs(t1.getCapacity() - numberOfGuests);
                    int diff2 = Math.abs(t2.getCapacity() - numberOfGuests);
                    return Integer.compare(diff1, diff2);
                })
                .orElse(availableTables.get(0));
    }
    
    private List<LocalDateTime> generateTimeSlots(LocalDateTime date, 
                                                 LocalTime openingTime, 
                                                 LocalTime closingTime, 
                                                 Integer duration) {
        LocalDateTime start = date.with(openingTime);
        LocalDateTime end = date.with(closingTime).minusMinutes(duration);
        
        List<LocalDateTime> slots = new java.util.ArrayList<>();
        LocalDateTime current = start;
        
        while (current.isBefore(end) || current.equals(end)) {
            slots.add(current);
            current = current.plusMinutes(30); // 30-minute intervals
        }
        
        return slots;
    }
}