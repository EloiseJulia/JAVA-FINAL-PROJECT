package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.AvailabilityResponse;
import com.restaurant.reservation_api.dto.RestaurantDTO;
import com.restaurant.reservation_api.dto.TableDTO;
import com.restaurant.reservation_api.dto.TimeSlotDTO;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.RestaurantTable;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {
    
    private static final int TIME_SLOT_DURATION_HOURS = 2;
    private static final int SLOT_INCREMENT_HOURS = 1;
    private static final int BOUNDARY_ADJUSTMENT_SECONDS = 1;
    
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final ReservationRepository reservationRepository;
    
    public RestaurantService(RestaurantRepository restaurantRepository,
                            RestaurantTableRepository tableRepository,
                            ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }
    
    public List<RestaurantDTO> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public RestaurantDTO getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return convertToDTO(restaurant);
    }
    
    public AvailabilityResponse checkAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));
        
        List<TimeSlotDTO> availableSlots = calculateAvailableTimeSlots(restaurant, date);
        
        return new AvailabilityResponse(
            restaurantId,
            date.atStartOfDay(),
            availableSlots
        );
    }
    
    private List<TimeSlotDTO> calculateAvailableTimeSlots(Restaurant restaurant, LocalDate date) {
        List<TimeSlotDTO> slots = new ArrayList<>();
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        
        LocalDateTime currentSlot = date.atTime(openingTime);
        LocalDateTime endOfDay = date.atTime(closingTime);
        
        while (currentSlot.plusHours(TIME_SLOT_DURATION_HOURS).isBefore(endOfDay.plusSeconds(BOUNDARY_ADJUSTMENT_SECONDS))) {
            LocalDateTime slotEnd = currentSlot.plusHours(TIME_SLOT_DURATION_HOURS);
            int availableTables = countAvailableTables(restaurant.getId(), currentSlot);
            
            if (availableTables > 0) {
                slots.add(new TimeSlotDTO(currentSlot, slotEnd, availableTables));
            }
            
            currentSlot = currentSlot.plusHours(SLOT_INCREMENT_HOURS);
        }
        
        return slots;
    }
    
    private int countAvailableTables(Long restaurantId, LocalDateTime reservationDateTime) {
        List<RestaurantTable> allTables = tableRepository.findByRestaurantId(restaurantId);
        int availableCount = 0;
        
        for (RestaurantTable table : allTables) {
            List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                table.getId(),
                List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED),
                reservationDateTime
            );
            
            if (conflicts.isEmpty()) {
                availableCount++;
            }
        }
        
        return availableCount;
    }
    
    private RestaurantDTO convertToDTO(Restaurant restaurant) {
        List<TableDTO> tableDTOs = restaurant.getTables().stream()
            .map(this::convertTableToDTO)
            .collect(Collectors.toList());
        
        return new RestaurantDTO(
            restaurant.getId(),
            restaurant.getName(),
            restaurant.getAddress(),
            restaurant.getPhone(),
            restaurant.getOpeningTime(),
            restaurant.getClosingTime(),
            tableDTOs
        );
    }
    
    private TableDTO convertTableToDTO(RestaurantTable table) {
        return new TableDTO(
            table.getId(),
            table.getTableNumber(),
            table.getCapacity()
        );
    }
}

