package com.restaurant.reservation_api.service.reservation;

import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.RestaurantTableResponse;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.service.restaurant.RestaurantService;
import com.restaurant.reservation_api.util.Constants;
import com.restaurant.reservation_api.util.TimeUtil;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class AvailabilityChecker {
    
    private final ReservationRepository reservationRepository;
    private final RestaurantService restaurantService;
    
    private final List<ReservationStatus> activeStatuses = 
        Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);
    
    public AvailabilityChecker(ReservationRepository reservationRepository,
                               RestaurantService restaurantService) {
        this.reservationRepository = reservationRepository;
        this.restaurantService = restaurantService;
    }
    
    public AvailabilityResponse checkAvailability(Long restaurantId, 
                                                  LocalDate date, 
                                                  LocalTime time,
                                                  Integer numberOfGuests) {
        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);
        validateReservationTime(date, time, restaurant);
        validateTimeSlotWithinHours(time, restaurant);
        
        List<RestaurantTable> allTables = restaurant.getTables();
        List<RestaurantTable> availableTables = findAvailableTables(
            restaurantId, date, time, numberOfGuests, allTables);
        
        return buildAvailabilityResponse(availableTables, numberOfGuests, time);
    }
    
    public List<LocalTime> suggestAlternativeTimes(Long restaurantId, 
                                                   LocalDate date, 
                                                   Integer numberOfGuests) {
        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);
        List<LocalTime> suggestions = new ArrayList<>();
        LocalTime currentTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        
        while (canAccommodateReservation(currentTime, closingTime)) {
            if (isTimeSlotAvailable(restaurantId, date, currentTime, numberOfGuests)) {
                suggestions.add(currentTime);
                if (suggestions.size() >= Constants.MAX_SUGGESTION_COUNT) break;
            }
            currentTime = currentTime.plusMinutes(Constants.SUGGESTION_TIME_INTERVAL_MINUTES);
        }
        
        return suggestions;
    }
    
    private List<RestaurantTable> findAvailableTables(Long restaurantId,
                                                      LocalDate date,
                                                      LocalTime time,
                                                      Integer numberOfGuests,
                                                      List<RestaurantTable> allTables) {
        List<RestaurantTable> capacityFilteredTables = filterByCapacity(allTables, numberOfGuests);
        return filterAvailableTables(capacityFilteredTables, date, time);
    }
    
    private boolean isTableAvailable(RestaurantTable table, LocalDate date, LocalTime time) {
        List<Reservation> existingReservations = reservationRepository
            .findByTableAndReservationDate(table, date);
        
        return existingReservations.stream()
                .filter(reservation -> activeStatuses.contains(reservation.getStatus()))
                .noneMatch(reservation -> isTimeOverlapping(time, reservation.getReservationTime()));
    }
    
    private boolean isTimeSlotAvailable(Long restaurantId, LocalDate date, 
                                       LocalTime time, Integer numberOfGuests) {
        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);
        
        if (!TimeUtil.isTimeSlotWithinHours(time, 
                                           Constants.RESERVATION_DURATION_MINUTES,
                                           restaurant.getOpeningTime(),
                                           restaurant.getClosingTime())) {
            return false;
        }
        
        List<RestaurantTable> allTables = restaurant.getTables();
        List<RestaurantTable> availableTables = findAvailableTables(
            restaurantId, date, time, numberOfGuests, allTables);
        
        return !availableTables.isEmpty();
    }
    
    private boolean canAccommodateReservation(LocalTime startTime, LocalTime closingTime) {
        return startTime.plusMinutes(Constants.RESERVATION_DURATION_MINUTES)
                       .isBefore(closingTime) || 
               startTime.plusMinutes(Constants.RESERVATION_DURATION_MINUTES)
                       .equals(closingTime);
    }
    
    private List<RestaurantTable> filterByCapacity(List<RestaurantTable> tables, Integer capacity) {
        return tables.stream()
                .filter(table -> table.getCapacity() >= capacity)
                .collect(Collectors.toList());
    }
    
    private List<RestaurantTable> filterAvailableTables(List<RestaurantTable> tables, 
                                                        LocalDate date, 
                                                        LocalTime time) {
        return tables.stream()
                .filter(table -> isTableAvailable(table, date, time))
                .collect(Collectors.toList());
    }
    
    private boolean isTimeOverlapping(LocalTime time1, LocalTime time2) {
        return TimeUtil.isReservationOverlapping(
            time1, time2,
            Constants.RESERVATION_DURATION_MINUTES,
            Constants.BUFFER_TIME_MINUTES
        );
    }
    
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
    
    private AvailabilityResponse buildAvailabilityResponse(List<RestaurantTable> availableTables,
                                                          Integer numberOfGuests,
                                                          LocalTime time) {
        AvailabilityResponse response = new AvailabilityResponse();
        response.setAvailable(!availableTables.isEmpty());
        
        if (!availableTables.isEmpty()) {
            List<RestaurantTableResponse> tableResponses = availableTables.stream()
                    .map(RestaurantTableResponse::from)
                    .collect(Collectors.toList());
            response.setAvailableTables(tableResponses);
            response.setMessage("Tables available for " + numberOfGuests + " guests at " + time);
        } else {
            response.setMessage("No tables available for the requested time and party size");
        }
        
        return response;
    }
}