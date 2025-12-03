package com.example.restaurant_reservation_system.service;

import com.example.restaurant_reservation_system.exception.BusinessException;
import com.example.restaurant_reservation_system.model.Reservation;
import com.example.restaurant_reservation_system.model.Restaurant;
import com.example.restaurant_reservation_system.model.Table;
import com.example.restaurant_reservation_system.repository.ReservationRepository;
import com.example.restaurant_reservation_system.repository.RestaurantRepository;
import com.example.restaurant_reservation_system.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.example.restaurant_reservation_system.service.ReservationService.DEFAULT_SLOT_MINUTES;

@Service
@Transactional
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,TableRepository tableRepository,ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Restaurant not found with ID: " + id));
    }

    public List<Table> getAvailableTables(Long restaurantId, LocalDateTime reservationTime) {
        validateFutureTime(reservationTime);
        Restaurant restaurant = getRestaurantById(restaurantId);
        validateOpeningHours(reservationTime, restaurant);

        LocalDateTime endTime = reservationTime.plusMinutes(DEFAULT_SLOT_MINUTES);

        // 获取该餐厅所有桌位
        List<Table> allTables = tableRepository.findByRestaurantId(restaurantId);

        // 找出已被占用的桌位 ID
        List<Reservation> occupied = reservationRepository.findReservationsByRestaurantAndTimeSlot(
                restaurantId, reservationTime, endTime
        );
        Set<Long> occupiedTableIds = occupied.stream()
                .map(r -> r.getTable().getId())
                .collect(Collectors.toSet());

        // 过滤出未被占用的桌位
        return allTables.stream()
                .filter(table -> !occupiedTableIds.contains(table.getId()))
                .toList();
    }

    // 复用 ReservationService 中的验证逻辑（可考虑提取为工具类）
    private void validateFutureTime(LocalDateTime time) {
        if (time.isBefore(LocalDateTime.now())) {
            throw new BusinessException("Time slot cannot be in the past");
        }
    }

    private void validateOpeningHours(LocalDateTime reservationTime, Restaurant restaurant) {
        LocalTime time = reservationTime.toLocalTime();
        LocalTime open = restaurant.getOpeningTime();
        LocalTime close = restaurant.getClosingTime();
        if (open == null || close == null) return;
        if (time.isBefore(open) || time.isAfter(close.minusMinutes(DEFAULT_SLOT_MINUTES))) {
            throw new BusinessException("Time slot must be within restaurant opening hours");
        }
    }
}
