package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.config.Constants;

import static com.restaurant.reservation_api.config.Constants.MAX_TIME_SLOTS;
import static com.restaurant.reservation_api.config.Constants.DAYS_TO_ADD_FOR_END_DATE;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.model.entity.Table;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AvailabilityService {

    private final ReservationRepository reservationRepository;
    private final RestaurantService restaurantService;

    public AvailabilityService(ReservationRepository reservationRepository, RestaurantService restaurantService) {
        this.reservationRepository = reservationRepository;
        this.restaurantService = restaurantService;
    }

    /**
     * Calculates all available time slots for a restaurant on a given date.
     * Filters out time slots that conflict with existing active reservations.
     */
    public List<LocalTime> calculateAvailableTimeSlots(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantService.getRestaurantEntity(restaurantId);
        
        if (!isValidOperatingHours(restaurant)) {
            return new ArrayList<>();
        }

        List<LocalTime> allTimeSlots = generateTimeSlots(restaurant);
        List<Reservation> activeReservations = getActiveReservationsForDate(restaurantId, date);

        return allTimeSlots.stream()
                .filter(slot -> isSlotAvailable(slot, date, activeReservations))
                .toList();
    }

    private boolean isValidOperatingHours(Restaurant restaurant) {
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        int slotDuration = Constants.RESERVATION_SLOT_DURATION_HOURS;

        if (closingTime.isBefore(openingTime) || closingTime.equals(openingTime)) {
            return false;
        }

        LocalTime maxSlotTime = closingTime.minusHours(slotDuration);
        return !maxSlotTime.isBefore(openingTime);
    }

    /**
     * Generates all possible time slots for a restaurant based on operating hours and slot duration.
     * Each slot is spaced by RESERVATION_SLOT_DURATION_HOURS.
     */
    private List<LocalTime> generateTimeSlots(Restaurant restaurant) {
        List<LocalTime> timeSlots = new ArrayList<>();
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        int slotDuration = Constants.RESERVATION_SLOT_DURATION_HOURS;
        LocalTime maxSlotTime = closingTime.minusHours(slotDuration);

        LocalTime currentSlot = openingTime;
        while (!currentSlot.isAfter(maxSlotTime)) {
            timeSlots.add(currentSlot);
            currentSlot = currentSlot.plusHours(slotDuration);

            if (timeSlots.size() > MAX_TIME_SLOTS) {
                break;
            }
        }

        return timeSlots;
    }

    private List<Reservation> getActiveReservationsForDate(Long restaurantId, LocalDate date) {
        LocalDateTime dateStart = date.atStartOfDay();
        LocalDateTime dateEnd = date.plusDays(DAYS_TO_ADD_FOR_END_DATE).atStartOfDay();

        return reservationRepository.findByRestaurantIdAndDate(restaurantId, dateStart, dateEnd)
                .stream()
                .filter(reservation -> reservation.getStatus() == ReservationStatus.PENDING
                        || reservation.getStatus() == ReservationStatus.CONFIRMED)
                .collect(Collectors.toList());
    }

    private boolean isSlotAvailable(LocalTime slot, LocalDate date, List<Reservation> activeReservations) {
        int slotDuration = Constants.RESERVATION_SLOT_DURATION_HOURS;
        LocalDateTime slotDateTime = date.atTime(slot);
        LocalDateTime slotEnd = slotDateTime.plusHours(slotDuration);

        return activeReservations.stream()
                .noneMatch(reservation -> hasTimeSlotConflict(slotDateTime, slotEnd, reservation, slotDuration));
    }

    /**
     * Checks if two time slots overlap using interval intersection logic.
     * Two intervals [start1, end1) and [start2, end2) overlap if start1 < end2 AND start2 < end1.
     */
    private boolean hasTimeSlotConflict(LocalDateTime slotStart, LocalDateTime slotEnd,
                                       Reservation reservation, int slotDuration) {
        LocalDateTime reservationStart = reservation.getReservationDateTime();
        LocalDateTime reservationEnd = reservationStart.plusHours(slotDuration);

        return reservationStart.isBefore(slotEnd) && slotStart.isBefore(reservationEnd);
    }

    /**
     * Checks if a specific table is available for a given time slot.
     * Queries for potentially conflicting reservations and verifies actual time overlap.
     * Returns true if no conflicts exist, false otherwise.
     */
    public boolean checkTableAvailability(Table table, LocalDateTime reservationDateTime, int durationHours) {
        LocalDateTime startTime = reservationDateTime;
        LocalDateTime endTime = reservationDateTime.plusHours(durationHours);
        
        List<Reservation> possibleConflicts = queryPossibleConflicts(table.getId(), startTime, endTime, durationHours);
        
        return !hasAnyConflict(possibleConflicts, startTime, endTime, durationHours);
    }

    /**
     * Queries for potentially conflicting reservations.
     * Queries reservations with start times in [startTime - duration, endTime) to capture all possible overlaps.
     */
    private List<Reservation> queryPossibleConflicts(Long tableId, LocalDateTime startTime, 
                                                     LocalDateTime endTime, int durationHours) {
        LocalDateTime startTimeMinusDuration = startTime.minusHours(durationHours);
        
        return reservationRepository.findConflictingReservations(
                tableId,
                List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED),
                startTime,
                endTime,
                startTimeMinusDuration
        );
    }

    /**
     * Checks if any reservation in the list conflicts with the given time slot.
     * Two time slots overlap if and only if: startA < endB AND startB < endA
     */
    private boolean hasAnyConflict(List<Reservation> possibleConflicts, LocalDateTime startTime, 
                                   LocalDateTime endTime, int durationHours) {
        for (Reservation reservation : possibleConflicts) {
            if (hasConflictWithReservation(reservation, startTime, endTime, durationHours)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if a single reservation conflicts with the given time slot.
     * Time slot A(startA, endA) and time slot B(startB, endB) overlap if: startA < endB AND startB < endA
     */
    private boolean hasConflictWithReservation(Reservation reservation, LocalDateTime startTime, 
                                              LocalDateTime endTime, int durationHours) {
        LocalDateTime existingStart = reservation.getReservationDateTime();
        LocalDateTime existingEnd = existingStart.plusHours(durationHours);
        
        return existingStart.isBefore(endTime) && startTime.isBefore(existingEnd);
    }
}

