package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.RestaurantResponse;
import com.restaurant.restaurant_api.dto.TableResponse;
import com.restaurant.restaurant_api.exception.ResourceNotFoundException;
import com.restaurant.restaurant_api.model.Restaurant;
import com.restaurant.restaurant_api.model.Reservation;
import com.restaurant.restaurant_api.model.ReservationTable;
import com.restaurant.restaurant_api.repository.RestaurantRepository;
import com.restaurant.restaurant_api.repository.TableRepository;
import com.restaurant.restaurant_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantService(
            RestaurantRepository restaurantRepository,
            TableRepository tableRepository,
            ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + id));
        return toResponse(restaurant);
    }

    public ReservationTable getTableById(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + tableId));
    }

    public List<TableResponse> getAvailableTablesOnDate(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        List<ReservationTable> allTables = restaurant.getTables();
        Set<Long> allTableIds = allTables.stream().map(ReservationTable::getId).collect(Collectors.toSet());

        List<Reservation> reservations = reservationRepository.findActiveReservationsByRestaurantAndDate(restaurantId,
                date);
        Set<Long> bookedTableIds = reservations.stream()
                .map(r -> r.getTable().getId())
                .collect(Collectors.toSet());

        Set<Long> availableTableIds = new HashSet<>(allTableIds);
        availableTableIds.removeAll(bookedTableIds);

        return allTables.stream()
                .filter(table -> availableTableIds.contains(table.getId()))
                .map(table -> new TableResponse(table.getId(), table.getTableNumber(), table.getCapacity()))
                .collect(Collectors.toList());
    }

    private RestaurantResponse toResponse(Restaurant restaurant) {
        List<TableResponse> tableResponses = restaurant.getTables().stream()
                .map(table -> new TableResponse(
                        table.getId(),
                        table.getTableNumber(),
                        table.getCapacity()))
                .collect(Collectors.toList());

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                tableResponses);
    }
}