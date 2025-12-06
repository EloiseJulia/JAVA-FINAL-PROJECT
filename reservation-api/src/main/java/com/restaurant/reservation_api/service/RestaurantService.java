// src/main/java/com/restaurant/reservation_api/service/RestaurantService.java
package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.exception.NotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepo;
    @Autowired
    private TableRepository tableRepo;
    @Autowired
    private ReservationRepository reservationRepo;

    @Transactional
    public Restaurant createRestaurant(CreateRestaurantRequest req) {
        Restaurant restaurant = Restaurant.builder()
                .name(req.name())
                .address(req.address())
                .phone(req.phone())
                .openingTime(req.openingTime() != null ? req.openingTime() : LocalTime.of(11, 0))
                .closingTime(req.closingTime() != null ? req.closingTime() : LocalTime.of(22, 0))
                .build();
        return restaurantRepo.save(restaurant);
    }

    @Transactional
    public Table addTable(Long restaurantId, int tableNumber, int capacity) {
        Restaurant restaurant = restaurantRepo.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant not found"));
        Table table = Table.builder()
                .tableNumber(tableNumber)
                .capacity(capacity)
                .restaurant(restaurant)
                .build();
        return tableRepo.save(table);
    }

    public List<Restaurant> getAll() {
        return restaurantRepo.findAll();
    }

    public Restaurant getRestaurant(Long id) {
        return restaurantRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Restaurant not found"));
    }

    public AvailabilityResponse getAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantRepo.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant not found"));

        LocalDateTime dayStart = date.atTime(restaurant.getOpeningTime());
        LocalDateTime dayEnd = date.atTime(restaurant.getClosingTime());
        List<LocalDateTime> slots = new ArrayList<>();

        LocalDateTime current = dayStart;
        while (!current.isAfter(dayEnd.minusHours(1))) {
            LocalDateTime slot = current;
            boolean booked = tableRepo.findByRestaurantId(restaurantId).stream()
                    .anyMatch(table -> reservationRepo.findByTableAndReservationTimeBetween(
                            table, slot.minusHours(1), slot.plusHours(1)).stream()
                            .anyMatch(r -> r.getStatus() == ReservationStatus.PENDING ||
                                    r.getStatus() == ReservationStatus.CONFIRMED));
            if (!booked)
                slots.add(slot);
            current = current.plusHours(2);
        }
        return new AvailabilityResponse(restaurantId, restaurant.getName(),
                date.atStartOfDay(), slots);
    }
}