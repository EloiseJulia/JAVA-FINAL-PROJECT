package com.example.restaurant_reservation_system.service;

import com.example.restaurant_reservation_system.dto.request.CreateRestaurantRequest;
import com.example.restaurant_reservation_system.dto.request.CreateTableRequest;
import com.example.restaurant_reservation_system.exception.BusinessException;
import com.example.restaurant_reservation_system.exception.NotFoundException;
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
                .orElseThrow(() -> new NotFoundException("Restaurant not found with ID: " + id));
    }

    public List<Table> getAvailableTables(Long restaurantId, LocalDateTime reservationTime) {
        validateFutureTime(reservationTime);
        Restaurant restaurant = getRestaurantById(restaurantId);
        validateOpeningHours(reservationTime, restaurant);

        LocalDateTime endTime = reservationTime.plusMinutes(DEFAULT_SLOT_MINUTES);

        // get all tables in the restaurants
        List<Table> allTables = tableRepository.findByRestaurantId(restaurantId);

        List<Reservation> occupied = reservationRepository.findReservationsByRestaurantAndTimeSlot(
                restaurantId, reservationTime, endTime
        );
        Set<Long> occupiedTableIds = occupied.stream()
                .map(r -> r.getTable().getId())
                .collect(Collectors.toSet());

        return allTables.stream()
                .filter(table -> !occupiedTableIds.contains(table.getId()))
                .toList();
    }

    public Restaurant createRestaurant(CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant(
                request.name(),
                request.address(),
                request.openingTime(),
                request.closingTime()
        );

        // connecting to tables
        for (CreateTableRequest tableReq : request.tables()) {
            Table table = new Table(restaurant, tableReq.capacity(), tableReq.tableNumber());
            restaurant.addTable(table);
        }

        return restaurantRepository.save(restaurant);
    }

    //Reuse method in ReservationService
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
