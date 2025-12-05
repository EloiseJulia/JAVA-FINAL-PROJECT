package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {
    private static final int DINING_DURATION_HOURS = 2;
    private static final String MSG_RESTAURANT_NOT_FOUND = "Restaurant not found";

    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.reservationRepository = reservationRepository;
    }

    public Restaurant createRestaurant(CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.name());
        restaurant.setAddress(request.address());
        restaurant.setPhoneNumber(request.phoneNumber());
        restaurant.setOpeningTime(request.openingTime());
        restaurant.setClosingTime(request.closingTime());

        if (request.tables() != null) {
            List<RestaurantTable> tables = request.tables().stream().map(tdto -> {
                RestaurantTable t = new RestaurantTable();
                t.setTableNumber(tdto.tableNumber());
                t.setCapacity(tdto.capacity());
                t.setRestaurant(restaurant);
                return t;
            }).collect(Collectors.toList());
            restaurant.setTables(tables);
        }
        return restaurantRepository.save(restaurant);
    }

    @Transactional(readOnly = true)
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MSG_RESTAURANT_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<RestaurantTable> getAvailableTables(Long restaurantId, LocalDate date, LocalTime time) {
        Restaurant restaurant = getRestaurantById(restaurantId);

        LocalDateTime requestStart = LocalDateTime.of(date, time);
        LocalDateTime requestEnd = requestStart.plusHours(DINING_DURATION_HOURS);

        LocalDateTime searchStart = requestStart.minusHours(DINING_DURATION_HOURS);
        LocalDateTime searchEnd = requestEnd.plusHours(DINING_DURATION_HOURS);

        List<Reservation> existingReservations = reservationRepository.findPotentialConflictsForRestaurant(
                restaurantId,
                ReservationStatus.CANCELLED,
                searchStart,
                searchEnd);

        Set<Long> bookedTableIds = existingReservations.stream()
                .filter(res -> {
                    LocalDateTime existingStart = res.getReservationTime();
                    LocalDateTime existingEnd = existingStart.plusHours(DINING_DURATION_HOURS);
                    return existingStart.isBefore(requestEnd) && existingEnd.isAfter(requestStart);
                })
                .map(res -> res.getTable().getId())
                .collect(Collectors.toSet());

        return restaurant.getTables().stream()
                .filter(table -> !bookedTableIds.contains(table.getId()))
                .collect(Collectors.toList());
    }
}