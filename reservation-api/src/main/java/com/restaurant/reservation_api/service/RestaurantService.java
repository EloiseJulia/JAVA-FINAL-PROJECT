package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.RestaurantTable;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class RestaurantService {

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

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> checkAvailability(Long restaurantId, LocalDateTime dateTime) {
        getRestaurantById(restaurantId); // check exist

        List<RestaurantTable> allTables = tableRepository.findByRestaurantId(restaurantId);
        LocalDateTime start = dateTime.minusHours(2);
        LocalDateTime end = dateTime.plusHours(2);

        List<Map<String, Object>> availableTables = new ArrayList<>();

        for (RestaurantTable table : allTables) {
            if (isTableFree(table, start, end)) {
                availableTables.add(createTableDto(table));
            }
        }

        return buildAvailabilityResponse(restaurantId, dateTime, availableTables);
    }

    // ==========================================
    // PRIVATE HELPER METHODS (Clean Code)
    // ==========================================

    // 辅助方法：检查单张桌子是否空闲
    private boolean isTableFree(RestaurantTable table, LocalDateTime start, LocalDateTime end) {
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                table.getId(), start, end, ReservationStatus.CANCELLED
        );
        return conflicts.isEmpty();
    }

    // 辅助方法：创建桌子的简单数据对象
    private Map<String, Object> createTableDto(RestaurantTable table) {
        Map<String, Object> tableInfo = new HashMap<>();
        tableInfo.put("id", table.getId());
        tableInfo.put("tableNumber", table.getTableNumber());
        tableInfo.put("capacity", table.getCapacity());
        return tableInfo;
    }

    // 辅助方法：构建最终返回的 Map
    private Map<String, Object> buildAvailabilityResponse(Long restaurantId, 
                                                        LocalDateTime dateTime, 
                                                        List<Map<String, Object>> availableTables) {
        Map<String, Object> response = new HashMap<>();
        response.put("restaurantId", restaurantId);
        response.put("requestDateTime", dateTime);
        response.put("availableTables", availableTables);
        response.put("totalAvailable", availableTables.size());
        return response;
    }
}