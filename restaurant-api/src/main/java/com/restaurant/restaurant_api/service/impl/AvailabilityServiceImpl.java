package com.restaurant.restaurant_api.service.impl;

import com.restaurant.restaurant_api.model.entity.Restaurant;
import com.restaurant.restaurant_api.model.entity.RestaurantTable;
import com.restaurant.restaurant_api.model.entity.Reservation;
import com.restaurant.restaurant_api.repository.ReservationRepository;
import com.restaurant.restaurant_api.repository.RestaurantTableRepository;
import com.restaurant.restaurant_api.service.AvailabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AvailabilityServiceImpl implements AvailabilityService {

    private final RestaurantTableRepository restaurantTableRepository;
    private final ReservationRepository reservationRepository;

    @Autowired
    public AvailabilityServiceImpl(RestaurantTableRepository restaurantTableRepository,
            ReservationRepository reservationRepository) {
        this.restaurantTableRepository = restaurantTableRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    public List<RestaurantTable> getAvailableTables(Restaurant restaurant, LocalDateTime dateTime) {
        // Fetch all tables for the given restaurant
        List<RestaurantTable> allTables = restaurantTableRepository.findByRestaurant(restaurant);

        // Find reservations for the given time
        List<Reservation> reservations = reservationRepository.findByRestaurantAndStartTime(restaurant, dateTime);

        // Extract the table IDs that are already reserved
        List<Long> reservedTableIds = reservations.stream()
                .map(reservation -> reservation.getTable().getId())
                .collect(Collectors.toList());

        // Return the tables that are not reserved
        return allTables.stream()
                .filter(table -> !reservedTableIds.contains(table.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isRestaurantAvailable(Restaurant restaurant, LocalDateTime dateTime) {
        // Check if there are any available tables at the given time
        List<RestaurantTable> availableTables = getAvailableTables(restaurant, dateTime);
        return !availableTables.isEmpty(); // Return true if there are available tables
    }
}
