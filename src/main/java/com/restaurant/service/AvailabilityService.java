package com.restaurant.service;

import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.entity.Restaurant;
import com.restaurant.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AvailabilityService {

    private final RestaurantRepository restaurantRepository;
    private final ReservationService reservationService;

    @Autowired
    public AvailabilityService(RestaurantRepository restaurantRepository,
            ReservationService reservationService) {
        this.restaurantRepository = restaurantRepository;
        this.reservationService = reservationService;
    }

    public List<TableResponse> checkAvailability(Long restaurantId, LocalDate date,
            LocalTime startTime, LocalTime endTime,
            Integer guests) {
        Restaurant restaurant = findRestaurantById(restaurantId);

        validateTimeRange(restaurant, startTime, endTime);
        validateFutureDate(date, startTime);

        return reservationService.findAvailableTables(restaurantId, date, startTime, endTime, guests)
                .stream()
                .map(this::mapToTableResponse)
                .collect(Collectors.toList());
    }

    private void validateTimeRange(Restaurant restaurant, LocalTime startTime, LocalTime endTime) {
        if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        if (startTime.isBefore(restaurant.getOpeningTime()) ||
                endTime.isAfter(restaurant.getClosingTime())) {
            throw new IllegalArgumentException("Time must be within restaurant hours: " +
                    restaurant.getOpeningTime() + " - " + restaurant.getClosingTime());
        }
    }

    private void validateFutureDate(LocalDate date, LocalTime time) {
        if (date.isBefore(LocalDate.now()) ||
                (date.equals(LocalDate.now()) && time.isBefore(LocalTime.now()))) {
            throw new IllegalArgumentException("Cannot check availability for past date/time");
        }
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private TableResponse mapToTableResponse(com.restaurant.model.entity.DiningTable table) {
        TableResponse response = new TableResponse();
        response.setId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        response.setLocation(table.getLocation());
        response.setRestaurantId(table.getRestaurant().getId());
        return response;
    }
}