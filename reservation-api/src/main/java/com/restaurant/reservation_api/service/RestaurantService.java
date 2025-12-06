package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.request.CreateRestaurantTableRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.util.MessageConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {

    @Value("${restaurant.dining.duration-hours:2}")
    private int diningDurationHours;
    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantService(RestaurantRepository r, ReservationRepository rs) {
        this.restaurantRepository = r;
        this.reservationRepository = rs;
    }

    public Restaurant createRestaurant(CreateRestaurantRequest request) {

        if (request.closingTime().isBefore(request.openingTime())) {
            throw new ValidationException(MessageConstants.INVALID_TIME_RANGE);
        }

        if (request.tables() != null) {
            Set<Integer> tableNumbers = new HashSet<>();
            for (CreateRestaurantTableRequest t : request.tables()) {
                if (!tableNumbers.add(t.tableNumber())) {
                    throw new ConflictException(MessageConstants.DUPLICATE_TABLE_NUMBER);
                }
            }
        }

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
        return restaurantRepository.findAllWithTables();
    }

    @Transactional(readOnly = true)
    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findByIdWithTables(id)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.RESTAURANT_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<RestaurantTable> getAvailableTables(Long restaurantId, LocalDate date, LocalTime time) {
        Restaurant restaurant = getRestaurantById(restaurantId);

        LocalDateTime requestStart = LocalDateTime.of(date, time);
        LocalDateTime requestEnd = requestStart.plusHours(diningDurationHours);

        LocalDateTime searchStart = requestStart.minusHours(diningDurationHours);
        LocalDateTime searchEnd = requestEnd;

        List<Reservation> existingReservations = reservationRepository.findPotentialConflictsForRestaurant(
                restaurantId,
                ReservationStatus.CANCELLED,
                searchStart,
                searchEnd);

        Set<Long> bookedTableIds = existingReservations.stream()
                .filter(res -> {
                    LocalDateTime existingStart = res.getReservationTime();
                    LocalDateTime existingEnd = existingStart.plusHours(diningDurationHours);
                    return existingStart.isBefore(requestEnd) && existingEnd.isAfter(requestStart);
                })
                .map(res -> res.getTable().getId())
                .collect(Collectors.toSet());

        return restaurant.getTables().stream()
                .filter(table -> !bookedTableIds.contains(table.getId()))
                .collect(Collectors.toList());
    }
}