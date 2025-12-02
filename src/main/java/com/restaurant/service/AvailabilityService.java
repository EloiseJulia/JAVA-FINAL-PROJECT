package com.restaurant.service;

import com.restaurant.model.dto.response.AvailabilityResponse;
import com.restaurant.model.entity.ReservationStatus;
import com.restaurant.model.entity.Restaurant;
import com.restaurant.model.entity.RestaurantTable;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AvailabilityService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    /**
     * 检查餐厅在特定日期的可用时间段
     */
    public AvailabilityResponse checkAvailability(Long restaurantId, LocalDate date, Integer numberOfGuests) {
        log.info("Checking availability for restaurant {} on date {} for {} guests",
                restaurantId, date, numberOfGuests);

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found with id: " + restaurantId));

        // 生成时间段（每2小时一个间隔）
        List<LocalTime> timeSlots = generateTimeSlots(restaurant.getOpeningTime(), restaurant.getClosingTime());

        List<AvailabilityResponse.TimeSlot> availableSlots = new ArrayList<>();

        for (LocalTime time : timeSlots) {
            List<AvailabilityResponse.TableAvailability> availableTables = findAvailableTables(restaurantId, date, time,
                    numberOfGuests);

            if (!availableTables.isEmpty()) {
                availableSlots.add(new AvailabilityResponse.TimeSlot(time, availableTables));
            }
        }

        AvailabilityResponse response = new AvailabilityResponse();
        response.setRestaurantId(restaurantId);
        response.setRestaurantName(restaurant.getName());
        response.setDate(date);
        response.setAvailableTimeSlots(availableSlots);

        return response;
    }

    /**
     * 查找在特定时间可用的餐桌
     */
    private List<AvailabilityResponse.TableAvailability> findAvailableTables(
            Long restaurantId, LocalDate date, LocalTime time, Integer numberOfGuests) {

        // 获取能容纳指定人数的餐桌
        List<RestaurantTable> suitableTables = tableRepository.findByRestaurantIdAndCapacityGreaterThanEqual(
                restaurantId, numberOfGuests);

        return suitableTables.stream()
                .filter(table -> isTableAvailable(table, date, time))
                .map(table -> new AvailabilityResponse.TableAvailability(
                        table.getId(), table.getTableNumber(), table.getCapacity()))
                .collect(Collectors.toList());
    }

    /**
     * 检查餐桌在特定时间是否可用
     */
    private boolean isTableAvailable(RestaurantTable table, LocalDate date, LocalTime time) {
        // 检查是否有冲突的预订
        return !reservationRepository.existsConflictingReservation(table.getId(), date, time);
    }

    /**
     * 生成时间段
     */
    private List<LocalTime> generateTimeSlots(LocalTime openingTime, LocalTime closingTime) {
        List<LocalTime> timeSlots = new ArrayList<>();
        LocalTime currentTime = openingTime;

        // 每2小时一个时间段
        while (currentTime.isBefore(closingTime)) {
            timeSlots.add(currentTime);
            currentTime = currentTime.plusHours(2);
        }

        return timeSlots;
    }

    /**
     * 获取所有餐厅在特定日期的可用性摘要
     */
    public List<AvailabilityResponse> getAllRestaurantsAvailability(LocalDate date, Integer numberOfGuests) {
        log.info("Checking availability for all restaurants on date {} for {} guests", date, numberOfGuests);

        return restaurantRepository.findAll().stream()
                .map(restaurant -> checkAvailability(restaurant.getId(), date, numberOfGuests))
                .filter(availability -> !availability.getAvailableTimeSlots().isEmpty())
                .collect(Collectors.toList());
    }
}