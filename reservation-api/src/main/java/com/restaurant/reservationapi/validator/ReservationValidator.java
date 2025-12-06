package com.restaurant.reservationapi.validator;

import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ValidationException;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.RestaurantTable;
import com.restaurant.reservationapi.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static com.restaurant.reservationapi.constants.ReservationConstants.RESERVATION_DURATION_HOURS;

/**
 * Validator component for reservation business rules.
 * Encapsulates complex validation logic for better maintainability and reusability.
 */
@Component
@RequiredArgsConstructor
public class ReservationValidator {

    private final ReservationRepository reservationRepository;

    /**
     * Validates all business rules for a new reservation.
     */
    public void validateNewReservation(
            RestaurantTable table,
            LocalDateTime reservationTime,
            Integer numberOfGuests) {
        validateReservationTime(reservationTime);
        validateOpeningHours(table, reservationTime);
        validateCapacity(table, numberOfGuests);
        checkForConflicts(table.getId(), reservationTime);
    }

    /**
     * Validates business rules for updating a reservation.
     */
    public void validateReservationUpdate(
            RestaurantTable table,
            LocalDateTime reservationTime,
            Integer numberOfGuests,
            Long excludeReservationId) {
        validateReservationTime(reservationTime);
        validateOpeningHours(table, reservationTime);
        validateCapacity(table, numberOfGuests);
        checkForConflictsExcludingId(table.getId(), reservationTime, excludeReservationId);
    }

    /**
     * Validates that reservation time is not in the past.
     */
    public void validateReservationTime(LocalDateTime reservationTime) {
        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot book reservations in the past");
        }
    }

    /**
     * Validates that reservation is within restaurant operating hours.
     */
    public void validateOpeningHours(RestaurantTable table, LocalDateTime reservationTime) {
        Restaurant restaurant = table.getRestaurant();
        LocalTime startTime = reservationTime.toLocalTime();
        LocalTime endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS).toLocalTime();

        validateStartTime(startTime, restaurant.getOpeningTime());
        validateNoMidnightCrossing(startTime, endTime);
        validateEndTime(endTime, restaurant.getClosingTime());
    }

    /**
     * Validates that guest count is valid and does not exceed table capacity.
     * Includes null checks and positive number validation.
     */
    public void validateCapacity(RestaurantTable table, Integer numberOfGuests) {
        // 空值检查
        if (numberOfGuests == null) {
            throw new ValidationException("Number of guests is required");
        }
        
        if (table == null || table.getCapacity() == null) {
            throw new ValidationException("Table information is incomplete");
        }
        
        // 正数验证
        if (numberOfGuests <= 0) {
            throw new ValidationException("Number of guests must be a positive number");
        }
        
        // 容量检查
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException(
                    "Number of guests (" + numberOfGuests +
                    ") exceeds table capacity (" + table.getCapacity() + ")");
        }
    }

    /**
     * Checks for conflicting reservations.
     */
    public void checkForConflicts(Long tableId, LocalDateTime reservationTime) {
        LocalDateTime startTime = reservationTime;
        LocalDateTime endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);

        List<Reservation> conflicts = reservationRepository
                .findConflictingReservations(tableId, startTime, endTime);

        if (!conflicts.isEmpty()) {
            throw new ConflictException("Table is already booked for this time slot");
        }
    }

    /**
     * Checks for conflicting reservations, excluding a specific reservation (for updates).
     */
    public void checkForConflictsExcludingId(
            Long tableId,
            LocalDateTime reservationTime,
            Long excludeId) {
        LocalDateTime startTime = reservationTime;
        LocalDateTime endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);

        List<Reservation> conflicts = reservationRepository
                .findConflictingReservationsExcludingId(tableId, startTime, endTime, excludeId);

        if (!conflicts.isEmpty()) {
            throw new ConflictException("Table is already booked for this time slot");
        }
    }

    // -------- Private Helper Methods --------

    private void validateStartTime(LocalTime startTime, LocalTime openingTime) {
        if (startTime.isBefore(openingTime)) {
            throw new ValidationException(
                    "Reservation cannot start before opening time (" + openingTime + ")");
        }
    }

    private void validateNoMidnightCrossing(LocalTime startTime, LocalTime endTime) {
        if (endTime.isBefore(startTime)) {
            throw new ValidationException(
                    "Reservation duration would extend past midnight. " +
                    "Reservations must be completed on the same day.");
        }
    }

    private void validateEndTime(LocalTime endTime, LocalTime closingTime) {
        if (endTime.isAfter(closingTime)) {
            throw new ValidationException(
                    "Reservation would end at " + endTime +
                    " which is after closing time (" + closingTime + "). " +
                    "Last reservation must start at least " +
                    RESERVATION_DURATION_HOURS + " hours before closing.");
        }
    }
}
