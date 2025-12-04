// service/AvailabilityService.java
package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.AvailabilityRequest;
import com.restaurant.reservationapi.dto.response.AvailabilityResponse;
import com.restaurant.reservationapi.dto.response.TableAvailability;
import com.restaurant.reservationapi.dto.response.TableResponse;
import com.restaurant.reservationapi.dto.response.TimeSlot;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.exception.ValidationException;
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

    public AvailabilityResponse checkAvailability(AvailabilityRequest request) {
        // 检查餐厅是否存在
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("餐厅不存在，ID: " + request.getRestaurantId()));

        // 验证查询时间不能是过去
        if (request.getDate().isBefore(LocalDateTime.now())) {
            throw new ValidationException("不能查询过去时间的可用性");
        }

        // 获取该餐厅的所有桌子
        List<DiningTable> tables = tableRepository.findByRestaurantId(request.getRestaurantId());

        // 生成从查询时间开始的可用时间段
        LocalDateTime queryTime = request.getDate();
        List<TableAvailability> tableAvailabilities = tables.stream()
                .map(table -> calculateAvailableSlotsForTable(table, queryTime))
                .collect(Collectors.toList());

        return new AvailabilityResponse(request.getRestaurantId(), queryTime, tableAvailabilities);
    }

    private TableAvailability calculateAvailableSlotsForTable(DiningTable table, LocalDateTime queryTime) {
        // 获取餐厅信息
        Restaurant restaurant = table.getRestaurant();
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();

        // 确定开始时间：取查询时间和餐厅开门时间的较晚者
        LocalDateTime startTime = determineStartTime(queryTime, openingTime);

        // 生成从开始时间到关门的可用时间段
        List<TimeSlot> allSlots = generateTimeSlots(startTime, closingTime);

        // 检查每个时间段是否可用
        List<TimeSlot> availableSlots = allSlots.stream()
                .filter(slot -> isSlotAvailable(table, slot))
                .collect(Collectors.toList());

        // 创建 TableResponse（只包含餐厅ID）
        TableResponse tableResponse = new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                restaurant.getId()
        );

        return new TableAvailability(tableResponse, availableSlots);
    }

    private LocalDateTime determineStartTime(LocalDateTime queryTime, LocalTime openingTime) {
        LocalDateTime todayOpening = queryTime.toLocalDate().atTime(openingTime);

        // 如果查询时间早于今天开门时间，从开门时间开始
        if (queryTime.isBefore(todayOpening)) {
            return todayOpening;
        }

        // 如果查询时间晚于今天开门时间，从查询时间开始（取整到最近的30分钟）
        return roundToNearest30Minutes(queryTime);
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

            // 如果时间段结束时间超过餐厅关门时间，跳过
            if (slotEnd.isAfter(dayEnd)) {
                break;
            }

            // 只添加未来的时间段
            if (currentSlotStart.isAfter(LocalDateTime.now())) {
                slots.add(new TimeSlot(currentSlotStart, slotEnd));
            }

            // 关键修改：恢复30分钟间隔，允许重叠的时间段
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
}