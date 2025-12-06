package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AvailabilityService {

    private final RestaurantTableRepository tableRepository;

    public AvailabilityService(RestaurantTableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    /**
     * Return available tables within the given time window.
     * Simple implementation: filter out tables that have conflicting active
     * reservations.
     */
    public List<RestaurantTable> findAvailableTables(Long restaurantId, LocalDateTime start, LocalDateTime end) {
        List<RestaurantTable> tables = tableRepository.findByRestaurantId(restaurantId);

        return tables.stream().filter(t -> {
            // check if this table has any active reservations that overlap with the given
            // time window
            for (Reservation r : t.getReservations()) {
                boolean overlap = r.getStartTime().isBefore(end) && r.getEndTime().isAfter(start);
                if (overlap && r.isActive()) {
                    return false;
                }
            }
            return true;
        }).sorted(Comparator.comparing(RestaurantTable::getCapacity)).collect(Collectors.toList());
    }

    /**
     * Simple greedy algorithm: select tables in descending order by capacity until
     * guest count is satisfied.
     * Returns an empty list if the guest count cannot be satisfied.
     */
    public List<RestaurantTable> pickTablesForGuests(List<RestaurantTable> availableTables, int guests) {
        List<RestaurantTable> sorted = new ArrayList<>(availableTables);
        sorted.sort(Comparator.comparing(RestaurantTable::getCapacity).reversed());
        List<RestaurantTable> chosen = new ArrayList<>();
        int cap = 0;
        for (RestaurantTable t : sorted) {
            chosen.add(t);
            cap += t.getCapacity();
            if (cap >= guests) {
                return chosen;
            }
        }
        return new ArrayList<>();
    }
}
