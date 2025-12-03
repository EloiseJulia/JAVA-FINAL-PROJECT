// service/AvailabilityService.java
package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.AvailabilityRequest;
import com.restaurant.reservationapi.dto.response.AvailabilityResponse;
import com.restaurant.reservationapi.dto.response.TableAvailability;
import com.restaurant.reservationapi.dto.response.TableResponse;
import com.restaurant.reservationapi.dto.response.RestaurantResponse;
import com.restaurant.reservationapi.dto.response.TimeSlot;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.ReservationStatus;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.TableRepository;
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

    private static final int SLOT_DURATION_HOURS = 2;
    private static final int TIME_SLOT_INTERVAL_MINUTES = 30;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private ReservationService reservationService;

    public AvailabilityResponse checkAvailability(AvailabilityRequest request) {
        // 检查餐厅是否存在
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("餐厅不存在，ID: " + request.getRestaurantId()));

        // 获取该餐厅的所有桌子
        List<DiningTable> tables = tableRepository.findByRestaurantId(request.getRestaurantId());

        // 生成当天的可用时间段
        LocalDateTime date = request.getDate();
        List<TableAvailability> tableAvailabilities = tables.stream()
                .map(table -> calculateAvailableSlotsForTable(table, date))
                .collect(Collectors.toList());

        return new AvailabilityResponse(request.getRestaurantId(), date, tableAvailabilities);
    }

    private TableAvailability calculateAvailableSlotsForTable(DiningTable table, LocalDateTime date) {
        // 获取餐厅信息
        Restaurant restaurant = table.getRestaurant();
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();

        // 生成当天的所有可能时间段
        List<TimeSlot> allSlots = generateTimeSlotsForDate(date, openingTime, closingTime);

        // 检查每个时间段是否可用
        List<TimeSlot> availableSlots = allSlots.stream()
                .filter(slot -> isSlotAvailable(table, slot))
                .collect(Collectors.toList());

        // 创建 TableResponse
        RestaurantResponse restaurantResponse = convertToRestaurantResponse(restaurant);
        TableResponse tableResponse = new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                restaurantResponse
        );

        return new TableAvailability(tableResponse, availableSlots);
    }

    private List<TimeSlot> generateTimeSlotsForDate(LocalDateTime date, LocalTime openingTime, LocalTime closingTime) {
        List<TimeSlot> slots = new ArrayList<>();
        LocalDateTime currentSlotStart = date.with(openingTime);
        LocalDateTime dayEnd = date.with(closingTime);

        while (currentSlotStart.isBefore(dayEnd)) {
            LocalDateTime slotEnd = currentSlotStart.plusHours(SLOT_DURATION_HOURS);
            if (slotEnd.isAfter(dayEnd)) {
                break;
            }
            slots.add(new TimeSlot(currentSlotStart, slotEnd));
            currentSlotStart = currentSlotStart.plusMinutes(TIME_SLOT_INTERVAL_MINUTES);
        }

        return slots;
    }

    private boolean isSlotAvailable(DiningTable table, TimeSlot slot) {
        // 检查该时间段内是否有已确认或待确认的预订
        List<Reservation> conflicts = reservationService.findConflictingReservations(
                table.getId(),
                slot.getStartTime(),
                slot.getEndTime(),
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)
        );

        return conflicts.isEmpty();
    }

    private RestaurantResponse convertToRestaurantResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime()
        );
    }
}