// service/AvailabilityService.java
package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.AvailabilityRequest;
import com.restaurant.reservationapi.dto.response.AvailabilityResponse;
import com.restaurant.reservationapi.dto.response.TableAvailability;
import com.restaurant.reservationapi.dto.response.TimeSlot;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.exception.ValidationException;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.ReservationStatus;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import com.restaurant.reservationapi.util.DtoConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AvailabilityService {

    // 常量定义
    private static final int SLOT_DURATION_HOURS = 2;
    private static final int TIME_SLOT_INTERVAL_MINUTES = 30;
    private static final int MINUTES_IN_HALF_HOUR = 30;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private DtoConverter dtoConverter;

    public AvailabilityResponse checkAvailability(AvailabilityRequest request) {
        validateRequest(request);
        Restaurant restaurant = getRestaurantById(request.getRestaurantId());
        List<DiningTable> tables = getRestaurantTables(request.getRestaurantId());

        List<TableAvailability> tableAvailabilities = calculateTableAvailabilities(tables, request.getDate());
        return new AvailabilityResponse(request.getRestaurantId(), request.getDate(), tableAvailabilities);
    }

    private void validateRequest(AvailabilityRequest request) {
        if (request.getDate().isBefore(LocalDateTime.now())) {
            throw new ValidationException("不能查询过去时间的可用性");
        }
    }

    private Restaurant getRestaurantById(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("餐厅不存在，ID: " + restaurantId));
    }

    private List<DiningTable> getRestaurantTables(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId);
    }

    private List<TableAvailability> calculateTableAvailabilities(List<DiningTable> tables, LocalDateTime queryTime) {
        return tables.stream()
                .map(table -> calculateAvailableSlotsForTable(table, queryTime))
                .collect(Collectors.toList());
    }

    private TableAvailability calculateAvailableSlotsForTable(DiningTable table, LocalDateTime queryTime) {
        Restaurant restaurant = table.getRestaurant();
        LocalDateTime startTime = determineStartTime(queryTime, restaurant.getOpeningTime());

        List<TimeSlot> allSlots = generateTimeSlots(startTime, restaurant.getClosingTime());
        List<TimeSlot> availableSlots = filterAvailableSlots(table, allSlots);

        return new TableAvailability(dtoConverter.toTableResponse(table), availableSlots);
    }

    private LocalDateTime determineStartTime(LocalDateTime queryTime, LocalTime openingTime) {
        LocalDateTime todayOpening = queryTime.toLocalDate().atTime(openingTime);
        return queryTime.isBefore(todayOpening) ? todayOpening : roundToNearest30Minutes(queryTime);
    }

    private LocalDateTime roundToNearest30Minutes(LocalDateTime time) {
        int minute = time.getMinute();
        int roundedMinute = (minute / MINUTES_IN_HALF_HOUR) * MINUTES_IN_HALF_HOUR;
        return time.withMinute(roundedMinute).withSecond(0).withNano(0);
    }

    private List<TimeSlot> generateTimeSlots(LocalDateTime startTime, LocalTime closingTime) {
        List<TimeSlot> slots = new ArrayList<>();
        LocalDateTime currentSlotStart = startTime;
        LocalDateTime dayEnd = startTime.toLocalDate().atTime(closingTime);

        while (currentSlotStart.isBefore(dayEnd)) {
            LocalDateTime slotEnd = currentSlotStart.plusHours(SLOT_DURATION_HOURS);

            if (slotEnd.isAfter(dayEnd)) break;
            if (currentSlotStart.isAfter(LocalDateTime.now())) {
                slots.add(new TimeSlot(currentSlotStart, slotEnd));
            }

            currentSlotStart = currentSlotStart.plusMinutes(TIME_SLOT_INTERVAL_MINUTES);
        }

        return slots;
    }

    private List<TimeSlot> filterAvailableSlots(DiningTable table, List<TimeSlot> slots) {
        return slots.stream()
                .filter(slot -> isSlotAvailable(table, slot))
                .collect(Collectors.toList());
    }

    private boolean isSlotAvailable(DiningTable table, TimeSlot slot) {
        List<Reservation> conflicts = reservationService.findConflictingReservations(
                table.getId(),
                slot.getStartTime(),
                slot.getEndTime(),
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)
        );
        return conflicts.isEmpty();
    }
}