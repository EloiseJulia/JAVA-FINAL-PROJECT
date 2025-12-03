package com.restaurant.service;

import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.RestaurantTableResponse;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.ReservationStatus;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.exception.custom.ResourceNotFoundException;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantService {
    
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final ReservationRepository reservationRepository;
    
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll()
            .stream()
            .map(this::toRestaurantResponse)
            .collect(Collectors.toList());
    }
    
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantById(id);
        return toRestaurantResponse(restaurant);
    }
    
    public List<RestaurantTableResponse> getRestaurantTables(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId)
            .stream()
            .map(this::toTableResponse)
            .collect(Collectors.toList());
    }
    
    public List<AvailabilityResponse> checkAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = findRestaurantById(restaurantId);
        List<RestaurantTable> tables = tableRepository
            .findByRestaurantIdAndIsActiveTrue(restaurantId);
        
        return tables.stream()
            .map(table -> checkTableAvailability(table, date, restaurant))
            .collect(Collectors.toList());
    }
    
    private AvailabilityResponse checkTableAvailability(RestaurantTable table, 
                                                       LocalDate date, 
                                                       Restaurant restaurant) {
        List<LocalDateTime> availableSlots = generateTimeSlots(date, restaurant)
            .stream()
            .filter(timeSlot -> isTimeSlotAvailable(table, timeSlot, restaurant))
            .collect(Collectors.toList());
        
        return new AvailabilityResponse(
            table.getId(),
            table.getTableNumber(),
            table.getCapacity(),
            availableSlots
        );
    }
    
    private List<LocalDateTime> generateTimeSlots(LocalDate date, Restaurant restaurant) {
        List<LocalDateTime> slots = new ArrayList<>();
        LocalTime currentTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        
        while (currentTime.isBefore(closingTime)) {
            slots.add(LocalDateTime.of(date, currentTime));
            currentTime = currentTime.plusMinutes(restaurant.getTimeSlotDuration());
        }
        
        return slots;
    }
    
    private boolean isTimeSlotAvailable(RestaurantTable table, 
                                       LocalDateTime timeSlot, 
                                       Restaurant restaurant) {
        if (timeSlot.isBefore(LocalDateTime.now())) {
            return false;
        }
        
        LocalDateTime slotEnd = timeSlot.plusMinutes(restaurant.getTimeSlotDuration());
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
            table.getId(),
            timeSlot,
            slotEnd,
            List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)
        );
        
        return conflicts.isEmpty();
    }
    
    public Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("failed to find restaurant " + id ));
    }
    
    public RestaurantTable findTableById(Long tableId) {
        return tableRepository.findById(tableId)
            .orElseThrow(() -> new ResourceNotFoundException("failed to find table " + tableId ));
    }
    
    private RestaurantResponse toRestaurantResponse(Restaurant restaurant) {
        return new RestaurantResponse(
            restaurant.getId(),
            restaurant.getName(),
            restaurant.getAddress(),
            restaurant.getPhone(),
            restaurant.getOpeningTime(),
            restaurant.getClosingTime(),
            restaurant.getTimeSlotDuration()
        );
    }
    
    private RestaurantTableResponse toTableResponse(RestaurantTable table) {
        return new RestaurantTableResponse(
            table.getId(),
            table.getTableNumber(),
            table.getCapacity(),
            table.isActive()
        );
    }
}