package com.restaurant.service;

import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.RestaurantSummaryResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;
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
    
    private static final String RESTAURANT_NOT_FOUND = "Restaurant not found with ID: ";
    private static final int TIME_SLOT_DURATION_HOURS = 2;
    
    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;
    
    public RestaurantService(
        RestaurantRepository restaurantRepository,
        TableRepository tableRepository,
        ReservationRepository reservationRepository
    ) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }
    
    @Transactional(readOnly = true)
    public List<RestaurantSummaryResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
            .map(this::mapToSummaryResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantById(id);
        return mapToResponse(restaurant);
    }
    
    @Transactional(readOnly = true)
    public AvailabilityResponse checkAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = findRestaurantById(restaurantId);
        List<Table> tables = tableRepository.findByRestaurantId(restaurantId);
        List<Reservation> reservations = reservationRepository.findByRestaurantIdAndDate(
            restaurantId, date.atStartOfDay(), date.plusDays(1).atStartOfDay()
        );
        
        List<AvailabilityResponse.AvailableTimeSlot> availableSlots = 
            calculateAvailableSlots(restaurant, tables, reservations, date);
        
        return new AvailabilityResponse(
            restaurant.getId(),
            restaurant.getName(),
            date,
            availableSlots
        );
    }
    
    @Transactional(readOnly = true)
    public Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(RESTAURANT_NOT_FOUND + id));
    }
    
    private List<AvailabilityResponse.AvailableTimeSlot> calculateAvailableSlots(
        Restaurant restaurant,
        List<Table> tables,
        List<Reservation> reservations,
        LocalDate date
    ) {
        List<AvailabilityResponse.AvailableTimeSlot> slots = new ArrayList<>();
        LocalTime currentTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        int maxIterations = 20;
        int iterationCount = 0;
        
        while (currentTime.plusHours(TIME_SLOT_DURATION_HOURS).isBefore(closingTime) ||
               currentTime.plusHours(TIME_SLOT_DURATION_HOURS).equals(closingTime)) {
            
            if (iterationCount++ >= maxIterations) {
                break;
            }
            
            LocalDateTime slotStart = date.atTime(currentTime);
            LocalDateTime slotEnd = slotStart.plusHours(TIME_SLOT_DURATION_HOURS);
            
            int availableTables = countAvailableTables(tables, reservations, slotStart, slotEnd);
            
            slots.add(new AvailabilityResponse.AvailableTimeSlot(
                currentTime.toString(),
                availableTables
            ));
            
            LocalTime nextTime = currentTime.plusHours(TIME_SLOT_DURATION_HOURS);
            if (nextTime.equals(currentTime) || nextTime.isBefore(currentTime)) {
                break;
            }
            currentTime = nextTime;
        }
        
        return slots;
    }
    
    private int countAvailableTables(
        List<Table> tables,
        List<Reservation> reservations,
        LocalDateTime slotStart,
        LocalDateTime slotEnd
    ) {
        List<ReservationStatus> activeStatuses = List.of(
            ReservationStatus.PENDING,
            ReservationStatus.CONFIRMED
        );
        
        int bookedTables = 0;
        for (Table table : tables) {
            boolean isBooked = reservations.stream()
                .anyMatch(r -> r.getTable().getId().equals(table.getId()) &&
                    activeStatuses.contains(r.getStatus()) &&
                    isTimeOverlapping(r.getReservationTime(), slotStart, slotEnd));
            
            if (isBooked) {
                bookedTables++;
            }
        }
        
        return tables.size() - bookedTables;
    }
    
    private boolean isTimeOverlapping(LocalDateTime reservationTime, LocalDateTime slotStart, LocalDateTime slotEnd) {
        LocalDateTime reservationEnd = reservationTime.plusHours(TIME_SLOT_DURATION_HOURS);
        return reservationTime.isBefore(slotEnd) && reservationEnd.isAfter(slotStart);
    }
    
    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        List<TableResponse> tableResponses = restaurant.getTables().stream()
            .map(this::mapTableToResponse)
            .collect(Collectors.toList());
        
        return new RestaurantResponse(
            restaurant.getId(),
            restaurant.getName(),
            restaurant.getAddress(),
            restaurant.getPhone(),
            restaurant.getOpeningTime(),
            restaurant.getClosingTime(),
            tableResponses
        );
    }
    
    private RestaurantSummaryResponse mapToSummaryResponse(Restaurant restaurant) {
        return new RestaurantSummaryResponse(
            restaurant.getId(),
            restaurant.getName(),
            restaurant.getAddress(),
            restaurant.getPhone(),
            restaurant.getOpeningTime(),
            restaurant.getClosingTime()
        );
    }
    
    private TableResponse mapTableToResponse(Table table) {
        return new TableResponse(
            table.getId(),
            table.getTableNumber(),
            table.getCapacity()
        );
    }
}

