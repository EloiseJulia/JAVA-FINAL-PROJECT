package com.restaurant.service;

import com.restaurant.config.ReservationRules;
import com.restaurant.entity.Customer;
import com.restaurant.entity.DiningTable;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.Restaurant;
import com.restaurant.enums.ReservationStatus;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.DiningTableRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.service.util.TimeSlotUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository diningTableRepository;
    private final CustomerRepository customerRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            RestaurantRepository restaurantRepository,
            DiningTableRepository diningTableRepository,
            CustomerRepository customerRepository
    ) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.diningTableRepository = diningTableRepository;
        this.customerRepository = customerRepository;
    }

    public Reservation createReservation(
            Long restaurantId,
            Long tableId,
            Long customerId,
            LocalDate date,
            LocalTime startTime,
            int guestCount
    ) {
        Restaurant restaurant = loadRestaurant(restaurantId);
        DiningTable table = loadTable(tableId);
        Customer customer = loadCustomer(customerId);
        validateReservation(restaurant, table, date, startTime, guestCount);
        return reservationRepository.save(
                buildReservation(restaurant, table, customer, date, startTime, guestCount)
        );
    }

    public Reservation getById(Long id) {
        return reservationRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    public Reservation cancel(Long id) {
        Reservation reservation = getById(id);
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Completed reservation cannot be cancelled");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setUpdatedAt(LocalDateTime.now());
        return reservationRepository.save(reservation);
    }

    public Reservation confirm(Long id) {
        Reservation reservation = getById(id);
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Only pending reservations can be confirmed");
        }
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setUpdatedAt(LocalDateTime.now());
        return reservationRepository.save(reservation);
    }

    public Reservation complete(Long id) {
        Reservation reservation = getById(id);
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only confirmed reservations can be completed");
        }
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation.setUpdatedAt(LocalDateTime.now());
        return reservationRepository.save(reservation);
    }

    public List<Reservation> getByCustomer(Long customerId) {
        loadCustomer(customerId);
        return reservationRepository.findByCustomerIdOrderByReservationDateDesc(customerId);
    }

    private Reservation buildReservation(
            Restaurant restaurant,
            DiningTable table,
            Customer customer,
            LocalDate date,
            LocalTime startTime,
            int guestCount
    ) {
        Reservation reservation = new Reservation();
        reservation.setRestaurant(restaurant);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setReservationDate(date);
        reservation.setStartTime(startTime);
        reservation.setDurationMinutes(ReservationRules.RESERVATION_DURATION_MINUTES);
        reservation.setGuestCount(guestCount);
        reservation.setStatus(ReservationStatus.PENDING);
        LocalDateTime now = LocalDateTime.now();
        reservation.setCreatedAt(now);
        reservation.setUpdatedAt(now);
        return reservation;
    }

    private void validateReservation(
            Restaurant restaurant,
            DiningTable table,
            LocalDate date,
            LocalTime startTime,
            int guestCount
    ) {
        validateTableBelongsToRestaurant(table, restaurant);
        validateGuestCount(guestCount, table.getCapacity());
        validateNotInPast(date, startTime);
        validateWithinOpeningHours(restaurant, startTime);
        validateNoConflict(table, date, startTime);
    }

    private Restaurant loadRestaurant(Long id) {
        return restaurantRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    }

    private DiningTable loadTable(Long id) {
        return diningTableRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
    }

    private Customer loadCustomer(Long id) {
        return customerRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    private void validateTableBelongsToRestaurant(DiningTable table, Restaurant restaurant) {
        if (!table.getRestaurant().getId().equals(restaurant.getId())) {
            throw new ValidationException("Table does not belong to restaurant");
        }
    }

    private void validateGuestCount(int guestCount, int capacity) {
        if (guestCount > capacity) {
            throw new ValidationException("Guest count exceeds table capacity");
        }
    }

    private void validateNotInPast(LocalDate date, LocalTime time) {
        LocalDateTime requested = LocalDateTime.of(date, time);
        if (requested.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot create reservation in the past");
        }
    }

    private void validateWithinOpeningHours(Restaurant restaurant, LocalTime startTime) {
        LocalTime endTime = startTime.plusMinutes(ReservationRules.RESERVATION_DURATION_MINUTES);
        if (startTime.isBefore(restaurant.getOpeningTime())
                || endTime.isAfter(restaurant.getClosingTime())) {
            throw new ValidationException("Reservation must be within opening hours");
        }
    }

    private void validateNoConflict(
            DiningTable table,
            LocalDate date,
            LocalTime startTime
    ) {
        LocalTime endTime = startTime.plusMinutes(ReservationRules.RESERVATION_DURATION_MINUTES);
        List<Reservation> existing = reservationRepository
                .findByTableAndReservationDate(table, date);
        boolean hasOverlap = existing
                .stream()
                .filter(reservation -> reservation.getStatus() != ReservationStatus.CANCELLED)
                .anyMatch(reservation -> TimeSlotUtils.overlaps(
                        startTime,
                        endTime,
                        reservation.getStartTime(),
                        reservation.getStartTime().plusMinutes(reservation.getDurationMinutes())
                ));
        if (hasOverlap) {
            throw new ConflictException("Table already reserved for this time");
        }
    }
}



