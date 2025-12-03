// service/ReservationValidator.java
package com.restaurant.service;

import com.restaurant.config.AppConstants;
import com.restaurant.entity.*;
import com.restaurant.exception.custom.BusinessRuleViolationException;
import com.restaurant.exception.custom.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReservationValidator {
    
    public void validateReservation(CreateReservationRequest request, 
                                   RestaurantTable table, 
                                   Customer customer) {
        validateTableActive(table);
        validatePartySize(request.getPartySize(), table.getCapacity());
        validateFutureReservation(request.getReservationTime());
        validateOpeningHours(request.getReservationTime(), table.getRestaurant());
    }
    
    public void validateNoDoubleBooking(RestaurantTable table, 
                                       LocalDateTime reservationTime,
                                       Restaurant restaurant,
                                       List<Reservation> existingReservations) {
        LocalDateTime slotStart = reservationTime;
        LocalDateTime slotEnd = slotStart.plusMinutes(restaurant.getTimeSlotDuration());
        
        for (Reservation reservation : existingReservations) {
            LocalDateTime existingStart = reservation.getReservationTime();
            LocalDateTime existingEnd = existingStart.plusMinutes(restaurant.getTimeSlotDuration());
            
            if (slotStart.isBefore(existingEnd) && slotEnd.isAfter(existingStart)) {
                throw new BusinessRuleViolationException("this period is booked");
            }
        }
    }
    
    private void validateTableActive(RestaurantTable table) {
        if (!table.isActive()) {
            throw new InvalidRequestException("this table is unavailable");
        }
    }
    
    private void validatePartySize(int partySize, int tableCapacity) {
        if (partySize < AppConstants.MIN_PARTY_SIZE) {
            throw new InvalidRequestException(
                String.format("customer must be %d at least", AppConstants.MIN_PARTY_SIZE));
        }
        if (partySize > tableCapacity) {
            throw new InvalidRequestException(
                String.format("beyond table capability(max%d)", tableCapacity));
        }
    }
    
    private void validateFutureReservation(LocalDateTime reservationTime) {
        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new InvalidRequestException("cannot book past time");
        }
    }
    
    private void validateOpeningHours(LocalDateTime reservationTime, Restaurant restaurant) {
        LocalTime time = reservationTime.toLocalTime();
        if (time.isBefore(restaurant.getOpeningTime()) || 
            time.isAfter(restaurant.getClosingTime())) {
            throw new BusinessRuleViolationException(
                String.format("book time must within work time（%s - %s）",
                    restaurant.getOpeningTime(),
                    restaurant.getClosingTime()));
        }
    }
}