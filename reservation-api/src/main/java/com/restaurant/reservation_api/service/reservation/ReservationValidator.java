package com.restaurant.reservation_api.service.reservation;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.exception.*;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import com.restaurant.reservation_api.service.restaurant.RestaurantService;
import com.restaurant.reservation_api.util.Constants;
import com.restaurant.reservation_api.util.TimeUtil;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Component
public class ReservationValidator {
    
    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final RestaurantService restaurantService;
    
    private final List<ReservationStatus> activeStatuses = 
        Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);
    
    public ReservationValidator(ReservationRepository reservationRepository,
                                RestaurantTableRepository tableRepository,
                                RestaurantService restaurantService) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.restaurantService = restaurantService;
    }
    
    public void validateReservationRequest(CreateReservationRequest request) {
        Restaurant restaurant = restaurantService.findRestaurantById(request.getRestaurantId());
        validateReservationTime(request.getReservationDate(), 
                               request.getReservationTime(), 
                               restaurant);
        validateTimeSlotWithinHours(request.getReservationTime(), restaurant);
        validateNumberOfGuests(request.getNumberOfGuests());
    }
    
    public RestaurantTable validateAndGetTable(CreateReservationRequest request) {
        RestaurantTable table = findTableById(request.getTableId());
        validateTableBelongsToRestaurant(table, request.getRestaurantId());
        validateTableCapacity(table, request.getNumberOfGuests());
        validateNoDoubleBooking(table, request.getReservationDate(), 
                               request.getReservationTime());
        return table;
    }
    
    public Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }
    
    // 其他验证方法（每个 ≤ 25行）
    private void validateReservationTime(LocalDate date, LocalTime time, Restaurant restaurant) {
        if (TimeUtil.isPastReservation(date, time)) {
            throw new ValidationException(Constants.ERROR_PAST_RESERVATION);
        }
        
        if (!TimeUtil.isWithinTimeRange(time, restaurant.getOpeningTime(), 
                                       restaurant.getClosingTime())) {
            throw new ValidationException(Constants.ERROR_OUTSIDE_HOURS);
        }
    }
    
    private void validateTimeSlotWithinHours(LocalTime time, Restaurant restaurant) {
        if (!TimeUtil.isTimeSlotWithinHours(time, 
                                           Constants.RESERVATION_DURATION_MINUTES,
                                           restaurant.getOpeningTime(),
                                           restaurant.getClosingTime())) {
            throw new ValidationException("Reservation time slot is not within restaurant hours");
        }
    }
    
    private void validateNumberOfGuests(Integer numberOfGuests) {
        if (numberOfGuests < Constants.MIN_GUESTS || 
            numberOfGuests > Constants.MAX_GUESTS) {
            throw new ValidationException(
                "Number of guests must be between " + Constants.MIN_GUESTS + 
                " and " + Constants.MAX_GUESTS);
        }
    }
    
    private RestaurantTable findTableById(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table", tableId));
    }
    
    private void validateTableBelongsToRestaurant(RestaurantTable table, Long restaurantId) {
        if (!table.getRestaurant().getId().equals(restaurantId)) {
            throw new ValidationException("Table does not belong to the specified restaurant");
        }
    }
    
    private void validateTableCapacity(RestaurantTable table, Integer numberOfGuests) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException(Constants.ERROR_EXCEEDS_CAPACITY);
        }
    }
    
    private void validateNoDoubleBooking(RestaurantTable table, LocalDate date, LocalTime time) {
        List<Reservation> existingReservations = reservationRepository
            .findByTableAndReservationDate(table, date);

        boolean hasOverlap = existingReservations.stream()
            .filter(res -> activeStatuses.contains(res.getStatus()))
            .anyMatch(res -> 
                TimeUtil.isReservationOverlapping(
                    time, 
                    res.getReservationTime(), 
                    Constants.RESERVATION_DURATION_MINUTES,
                    Constants.BUFFER_TIME_MINUTES
                )
            );

        if (hasOverlap) {
            throw new ConflictException(Constants.ERROR_DOUBLE_BOOKING);
        }
    }
}