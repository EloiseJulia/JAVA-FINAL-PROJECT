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
 * 可用性查询服务 - 核心算法
 * 负责查询餐厅在指定日期和时间段的可用性
 */
@Service
@Transactional(readOnly = true)
public class AvailabilityService {

    private static final int RESERVATION_DURATION_HOURS = 2;  // 预订时长2小时
    private static final int TIME_SLOT_INTERVAL_MINUTES = 30;  // 时间段间隔30分钟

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
     * 查询餐厅在指定日期的所有可用时段
     */
    public AvailabilityResponse getAvailability(Long restaurantId, LocalDate date) {
        // 1. 验证餐厅存在
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", restaurantId));

        // 2. 获取所有餐桌
        List<Table> tables = tableRepository.findByRestaurantId(restaurantId);
        if (tables.isEmpty()) {
            return new AvailabilityResponse(restaurantId, restaurant.getName(), date, new ArrayList<>());
        }

        // 3. 生成所有可能的时间段
        List<TimeSlotInfo> timeSlots = generateTimeSlots(restaurant, date, tables);

        return new AvailabilityResponse(restaurantId, restaurant.getName(), date, timeSlots);
    }

    /**
     * 检查特定时间和餐桌是否可用
     */
    public boolean isTableAvailable(Long tableId, LocalDateTime reservationTime, Integer partySize) {
        // 1. 验证餐桌存在
        Table table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table", tableId));

        // 2. 检查餐桌容量
        if (partySize > table.getCapacity()) {
            return false;
        }

        // 3. 检查餐桌状态
        if (table.getStatus() != TableStatus.AVAILABLE) {
            return false;
        }

        // 4. 检查餐厅营业时间
        Restaurant restaurant = table.getRestaurant();
        if (!isWithinOperatingHours(reservationTime, restaurant)) {
            return false;
        }

        // 5. 检查时间冲突
        LocalDateTime endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                tableId, reservationTime, endTime);

        return conflicts.isEmpty();
    }

    /**
     * 查找餐厅中可用的餐桌（自动分配）
     */
    public Table findBestAvailableTable(Long restaurantId, LocalDateTime reservationTime, Integer partySize) {
        // 1. 获取所有可用餐桌
        List<Table> tables = tableRepository.findByRestaurantId(restaurantId);

        // 2. 筛选容量合适且状态可用的餐桌
        List<Table> suitableTables = tables.stream()
                .filter(t -> t.getCapacity() >= partySize)
                .filter(t -> t.getStatus() == TableStatus.AVAILABLE)
                .collect(Collectors.toList());

        if (suitableTables.isEmpty()) {
            return null;
        }

        // 3. 找到第一个在该时间段没有冲突的餐桌
        LocalDateTime endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);
        for (Table table : suitableTables) {
            List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                    table.getId(), reservationTime, endTime);
            if (conflicts.isEmpty()) {
                return table;
            }
        }

        return null;  // 没有可用餐桌
    }

    /**
     * 验证预订时间是否有效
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
     * 检查预订时间是否在餐厅营业时间内
     */
    public boolean isWithinOperatingHours(LocalDateTime reservationTime, Restaurant restaurant) {
        LocalTime time = reservationTime.toLocalTime();
        LocalTime endTime = time.plusHours(RESERVATION_DURATION_HOURS);

        return !time.isBefore(restaurant.getOpenTime()) &&
               !endTime.isAfter(restaurant.getCloseTime());
    }

    /**
     * 生成当天所有可能的时间段
     */
    private List<TimeSlotInfo> generateTimeSlots(Restaurant restaurant, LocalDate date, List<Table> tables) {
        List<TimeSlotInfo> timeSlots = new ArrayList<>();
        
        LocalTime currentTime = restaurant.getOpenTime();
        LocalTime closeTime = restaurant.getCloseTime();

        // 生成时间段，每30分钟一个
        while (!currentTime.plusHours(RESERVATION_DURATION_HOURS).isAfter(closeTime)) {
            LocalDateTime startTime = LocalDateTime.of(date, currentTime);
            LocalDateTime endTime = startTime.plusHours(RESERVATION_DURATION_HOURS);

            // 计算该时段的可用餐桌数
            int availableCount = countAvailableTables(tables, startTime, endTime);

            if (availableCount > 0) {
                timeSlots.add(new TimeSlotInfo(startTime, endTime, availableCount));
            }

            currentTime = currentTime.plusMinutes(TIME_SLOT_INTERVAL_MINUTES);
        }

        return timeSlots;
    }

    /**
     * 计算指定时间段内的可用餐桌数量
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
