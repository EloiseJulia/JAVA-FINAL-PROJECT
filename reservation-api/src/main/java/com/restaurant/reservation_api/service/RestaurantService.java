package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private static final int DINING_DURATION_HOURS = 2;
    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository; // 需要注入这个

    public RestaurantService(RestaurantRepository restaurantRepository, ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.reservationRepository = reservationRepository;
    }

    public Restaurant createRestaurant(Restaurant restaurant) {
        if (restaurant.getTables() != null) {
            restaurant.getTables().forEach(table -> table.setRestaurant(restaurant));
        }
        return restaurantRepository.save(restaurant);
    }

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    }

    public List<RestaurantTable> getAvailableTables(Long restaurantId, LocalDate date, LocalTime time) {
        Restaurant restaurant = getRestaurantById(restaurantId);

        LocalDateTime requestDateTime = LocalDateTime.of(date, time);
        LocalDateTime startWindow = requestDateTime.minusHours(DINING_DURATION_HOURS);
        LocalDateTime endWindow = requestDateTime.plusHours(DINING_DURATION_HOURS);

        List<Long> bookedTableIds = reservationRepository.findBookedTableIds(
                restaurantId,
                ReservationStatus.CANCELLED,
                startWindow,
                endWindow);

        return restaurant.getTables().stream()
                .filter(table -> !bookedTableIds.contains(table.getId()))
                .collect(Collectors.toList());
    }
}