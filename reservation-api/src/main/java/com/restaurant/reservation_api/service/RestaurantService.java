package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RestaurantService {

        private final RestaurantRepository restaurantRepository;

        @Autowired
        public RestaurantService(RestaurantRepository restaurantRepository) {
                this.restaurantRepository = restaurantRepository;
        }

        // 返回 DTO 列表
        public List<RestaurantResponse> getAllRestaurants() {
                return restaurantRepository.findAll().stream()
                                .map(this::toRestaurantResponse)
                                .collect(Collectors.toList());
        }

        // 返回单个 DTO
        public RestaurantResponse getRestaurantById(Long id) {
                Restaurant restaurant = restaurantRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Restaurant not found with id: " + id));
                return toRestaurantResponse(restaurant);
        }

        // 返回桌子的 DTO 列表
        public List<TableResponse> getTablesByRestaurant(Long restaurantId) {
                Restaurant restaurant = restaurantRepository.findById(restaurantId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Restaurant not found with id: " + restaurantId));

                return restaurant.getTables().stream()
                                .map(table -> new TableResponse(
                                                table.getId(),
                                                table.getTableNumber(),
                                                table.getCapacity()))
                                .collect(Collectors.toList());
        }

        // 获取指定日期的可用时间段
        public List<LocalTime> getAvailableTimeSlots(Long restaurantId, LocalDate date) {
                Restaurant restaurant = restaurantRepository.findById(restaurantId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Restaurant not found with id: " + restaurantId));

                LocalTime openingTime = restaurant.getOpeningTime();
                LocalTime closingTime = restaurant.getClosingTime();

                // 生成所有可能的时间段（每2小时一个时间段）
                List<LocalTime> allTimeSlots = generateTimeSlots(openingTime, closingTime);

                // 获取所有桌子的预订
                Set<LocalTime> bookedSlots = new HashSet<>();
                for (RestaurantTable table : restaurant.getTables()) {
                        for (Reservation reservation : table.getReservations()) {
                                if (reservation.getDate().equals(date) &&
                                                reservation.getStatus() != ReservationStatus.CANCELLED) {
                                        bookedSlots.add(reservation.getStartTime());
                                }
                        }
                }

                // 过滤掉已预订的时间段
                return allTimeSlots.stream()
                                .filter(slot -> !bookedSlots.contains(slot))
                                .collect(Collectors.toList());
        }

        // 生成时间段列表
        private List<LocalTime> generateTimeSlots(LocalTime openingTime, LocalTime closingTime) {
                List<LocalTime> slots = new ArrayList<>();
                LocalTime current = openingTime;

                while (current.plusHours(2).isBefore(closingTime) ||
                                current.plusHours(2).equals(closingTime)) {
                        slots.add(current);
                        current = current.plusHours(2);
                }

                return slots;
        }

        // 加分项：智能查询 - 根据人数和日期查询可用桌子及时段
        public Map<String, Object> getAvailableTablesWithSlots(Long restaurantId, LocalDate date, int guestCount) {
                Restaurant restaurant = restaurantRepository.findById(restaurantId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Restaurant not found with id: " + restaurantId));

                Map<String, Object> result = new HashMap<>();
                result.put("restaurantId", restaurantId);
                result.put("restaurantName", restaurant.getName());
                result.put("date", date);
                result.put("guestCount", guestCount);

                List<Map<String, Object>> availableTables = new ArrayList<>();

                for (RestaurantTable table : restaurant.getTables()) {
                        if (table.getCapacity() >= guestCount) {
                                List<LocalTime> availableSlots = getAvailableTimeSlotsForTable(table, date);
                                if (!availableSlots.isEmpty()) {
                                        Map<String, Object> tableInfo = new HashMap<>();
                                        tableInfo.put("tableId", table.getId());
                                        tableInfo.put("tableNumber", table.getTableNumber());
                                        tableInfo.put("capacity", table.getCapacity());
                                        tableInfo.put("availableSlots", availableSlots);
                                        availableTables.add(tableInfo);
                                }
                        }
                }

                result.put("availableTables", availableTables);
                return result;
        }

        private List<LocalTime> getAvailableTimeSlotsForTable(RestaurantTable table, LocalDate date) {
                Restaurant restaurant = table.getRestaurant();
                LocalTime openingTime = restaurant.getOpeningTime();
                LocalTime closingTime = restaurant.getClosingTime();

                List<LocalTime> allTimeSlots = generateTimeSlots(openingTime, closingTime);
                Set<LocalTime> bookedSlots = new HashSet<>();

                for (Reservation reservation : table.getReservations()) {
                        if (reservation.getDate().equals(date) &&
                                        reservation.getStatus() != ReservationStatus.CANCELLED) {
                                bookedSlots.add(reservation.getStartTime());
                        }
                }

                return allTimeSlots.stream()
                                .filter(slot -> !bookedSlots.contains(slot))
                                .collect(Collectors.toList());
        }

        // 私有转换方法
        private RestaurantResponse toRestaurantResponse(Restaurant r) {
                List<TableResponse> tables = r.getTables().stream()
                                .map(t -> new TableResponse(t.getId(), t.getTableNumber(), t.getCapacity()))
                                .collect(Collectors.toList());

                return new RestaurantResponse(
                                r.getId(),
                                r.getName(),
                                r.getAddress(),
                                r.getPhone(),
                                r.getOpeningTime(),
                                r.getClosingTime(),
                                tables);
        }
}