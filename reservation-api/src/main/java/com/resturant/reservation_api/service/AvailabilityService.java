package com.resturant.reservation_api.service;

import com.resturant.reservation_api.dto.response.AvailabilityResponse;
import com.resturant.reservation_api.dto.response.AvailabilityResponse.TimeSlotInfo;
import com.resturant.reservation_api.exception.InvalidReservationTimeException;
import com.resturant.reservation_api.exception.ResourceNotFoundException;
import com.resturant.reservation_api.model.Reservation;
import com.resturant.reservation_api.model.Restaurant;
import com.resturant.reservation_api.model.Table;
import com.resturant.reservation_api.model.enums.ReservationStatus;
import com.resturant.reservation_api.model.enums.TableStatus;
import com.resturant.reservation_api.repository.ReservationRepository;
import com.resturant.reservation_api.repository.RestaurantRepository;
import com.resturant.reservation_api.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Availability query service - Core algorithm
 * Responsible for checking restaurant availability for specified dates and time periods
 */
@Service
@Transactional(readOnly = true)
public class AvailabilityService {

    private static final int RESERVATION_DURATION_HOURS = 2;  // Reservation duration: 2 hours
    private static final int TIME_SLOT_INTERVAL_MINUTES = 30;  // Time slot interval: 30 minutes

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    public AvailabilityService(RestaurantRepository restaurantRepository,
                               TableRepository tableRepository,
                               ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Query all available time slots for restaurant on specified date
     */
    public AvailabilityResponse getAvailability(Long restaurantId, LocalDate date) {
        // 1. Validate restaurant exists
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", restaurantId));

        // 2. Get all tables
        List<Table> tables = tableRepository.findByRestaurantId(restaurantId);
        if (tables.isEmpty()) {
            return new AvailabilityResponse(restaurantId, restaurant.getName(), date, new ArrayList<>());
        }

        // 3. Generate all possible time slots
        List<TimeSlotInfo> timeSlots = generateTimeSlots(restaurant, date, tables);

        return new AvailabilityResponse(restaurantId, restaurant.getName(), date, timeSlots);
    }

    /**
     * 检查特定时间和餐桌是否可用
     */
    public boolean isTableAvailable(Long tableId, LocalDateTime reservationTime, Integer partySize) {
        // 1. Validate table exists
        Table table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table", tableId));

        // 2. Check table capacity
        if (partySize > table.getCapacity()) {
            return false;
        }

        // 3. Check table status
        if (table.getStatus() != TableStatus.AVAILABLE) {
            return false;
        }

        // 4. Check restaurant operating hours
        Restaurant restaurant = table.getRestaurant();
        if (!isWithinOperatingHours(reservationTime, restaurant)) {
            return false;
        }

        // 5. Check time conflicts
        LocalDateTime endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                tableId, reservationTime, endTime);

        return conflicts.isEmpty();
    }

    /**
     * Find best available table in restaurant (auto-assignment)
     */
    public Table findBestAvailableTable(Long restaurantId, LocalDateTime reservationTime, Integer partySize) {
        // 1. Get all available tables
        List<Table> tables = tableRepository.findByRestaurantId(restaurantId);

        // 2. Filter tables with suitable capacity and available status
        List<Table> suitableTables = tables.stream()
                .filter(t -> t.getCapacity() >= partySize)
                .filter(t -> t.getStatus() == TableStatus.AVAILABLE)
                .collect(Collectors.toList());

        if (suitableTables.isEmpty()) {
            return null;
        }

        // 3. Find first table without conflicts in this time slot
        LocalDateTime endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);
        for (Table table : suitableTables) {
            List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                    table.getId(), reservationTime, endTime);
            if (conflicts.isEmpty()) {
                return table;
            }
        }

        return null;  // No available table found
    }

    /**
     * Validate if reservation time is valid
     */
    public void validateReservationTime(LocalDateTime reservationTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime minFuture = now.plusHours(1);
        LocalDateTime maxFuture = now.plusDays(30);

        if (reservationTime.isBefore(minFuture)) {
            throw new InvalidReservationTimeException("Must book at least 1 hour in advance");
        }
        if (reservationTime.isAfter(maxFuture)) {
            throw new InvalidReservationTimeException("Cannot book more than 30 days in advance");
        }
    }

    /**
     * Check if reservation time is within restaurant operating hours
     */
    public boolean isWithinOperatingHours(LocalDateTime reservationTime, Restaurant restaurant) {
        LocalTime time = reservationTime.toLocalTime();
        LocalTime endTime = time.plusHours(RESERVATION_DURATION_HOURS);

        return !time.isBefore(restaurant.getOpenTime()) &&
               !endTime.isAfter(restaurant.getCloseTime());
    }

    /**
     * Generate all possible time slots for the day
     */
    private List<TimeSlotInfo> generateTimeSlots(Restaurant restaurant, LocalDate date, List<Table> tables) {
        List<TimeSlotInfo> timeSlots = new ArrayList<>();
        
        LocalTime currentTime = restaurant.getOpenTime();
        LocalTime closeTime = restaurant.getCloseTime();

        // 生成时间段，每30分钟一个
        while (!currentTime.plusHours(RESERVATION_DURATION_HOURS).isAfter(closeTime)) {
            LocalDateTime startTime = LocalDateTime.of(date, currentTime);
            LocalDateTime endTime = startTime.plusHours(RESERVATION_DURATION_HOURS);

            // Calculate available table count for this time slot
            int availableCount = countAvailableTables(tables, startTime, endTime);

            if (availableCount > 0) {
                timeSlots.add(new TimeSlotInfo(startTime, endTime, availableCount));
            }

            currentTime = currentTime.plusMinutes(TIME_SLOT_INTERVAL_MINUTES);
        }

        return timeSlots;
    }

    /**
     * Calculate available table count within specified time range
     */
    private int countAvailableTables(List<Table> tables, LocalDateTime startTime, LocalDateTime endTime) {
        int count = 0;
        for (Table table : tables) {
            if (table.getStatus() == TableStatus.AVAILABLE) {
                List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                        table.getId(), startTime, endTime);
                if (conflicts.isEmpty()) {
                    count++;
                }
            }
        }
        return count;
    }
}
