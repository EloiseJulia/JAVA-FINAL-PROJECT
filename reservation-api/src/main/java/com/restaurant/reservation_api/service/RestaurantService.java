package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.RestaurantTable;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository; // 需引入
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

    // 获取所有餐厅
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    // 获取单个餐厅详情
    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> checkAvailability(Long restaurantId, LocalDateTime dateTime) {
        getRestaurantById(restaurantId);
        // 1. 获取该餐厅所有桌子
        // (需确保 RestaurantTableRepository 只有 findByRestaurantId 方法，或者直接用 restaurant.getTables())
        // 这里用 Repository 查比较稳妥，避免 Lazy 加载问题
        List<RestaurantTable> allTables = tableRepository.findByRestaurantId(restaurantId);

        // 2. 定义时间窗口 (前后2小时)
        LocalDateTime start = dateTime.minusHours(2);
        LocalDateTime end = dateTime.plusHours(2);

        List<Map<String, Object>> availableTables = new ArrayList<>();

        for (RestaurantTable table : allTables) {
            // 3. 检查冲突
            List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                    table.getId(), start, end, ReservationStatus.CANCELLED
            );

            // 4. 如果没有冲突，就是可用的
            if (conflicts.isEmpty()) {
                Map<String, Object> tableInfo = new HashMap<>();
                tableInfo.put("id", table.getId());
                tableInfo.put("tableNumber", table.getTableNumber());
                tableInfo.put("capacity", table.getCapacity());
                availableTables.add(tableInfo);
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("restaurantId", restaurantId);
        response.put("requestDateTime", dateTime);
        response.put("availableTables", availableTables);
        response.put("totalAvailable", availableTables.size());

        return response;
    }
}