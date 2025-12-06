package com.restaurant.service;

import com.restaurant.exception.*;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Restaurant;
import com.restaurant.model.TableEntity;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Service for reservation operations.
 */
@Service
@Transactional
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerService customerService;

    public ReservationService(
            ReservationRepository reservationRepository,
            TableRepository tableRepository,
            CustomerService customerService) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerService = customerService;
    }

    /** Create reservation with conflict checks */
    public Reservation createReservation(String customerName, String phoneSuffix, Long tableId, LocalDateTime time,
            int guests) {

        // 1) Verify customer identity
        Customer customer = customerService.findCustomerForReservation(customerName, phoneSuffix);

        // 2) Load table
        TableEntity table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        // 3) Check capacity
        if (table.getCapacity() < guests) {
            throw new ValidationException(
                    String.format("Table capacity (%d) is not enough for %d guests", table.getCapacity(), guests));
        }

        // 4) Check if reservation time is in the past
        if (time.isBefore(LocalDateTime.now())) {
            throw new PastReservationException(time);
        }

        // 5) Check if reservation time is within restaurant operating hours
        Restaurant restaurant = table.getRestaurant();
        LocalTime reservationTime = time.toLocalTime();
        if (reservationTime.isBefore(restaurant.getOpeningTime()) ||
                reservationTime.isAfter(restaurant.getClosingTime())) {
            throw new OutsideOperatingHoursException(restaurant.getOpeningTime(), restaurant.getClosingTime());
        }

        // 6) Check time conflict based on standard meal duration (2 hours)
        final int MEAL_DURATION_MINUTES = 120;
        LocalDateTime start = time.minusMinutes(MEAL_DURATION_MINUTES - 1);
        LocalDateTime end = time.plusMinutes(MEAL_DURATION_MINUTES - 1);
        List<Reservation> conflicts = reservationRepository.findByTableIdAndReservationTimeBetween(tableId, start, end);

        // Filter out cancelled reservations from conflicts
        List<Reservation> activeConflicts = conflicts.stream()
                .filter(r -> r.getStatus() != ReservationStatus.CANCELLED)
                .toList();

        if (!activeConflicts.isEmpty()) {
            throw new ConflictException("Table is already reserved at this time");
        }

        // 7) Create reservation
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationTime(time);
        reservation.setNumberOfGuests(guests);
        reservation.setStatus(ReservationStatus.CONFIRMED);

        return reservationRepository.save(reservation);
    }

    /** Cancel reservation by reservation ID */
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        // Check if reservation can be cancelled
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ValidationException("Reservation is already cancelled");
        }

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new InvalidReservationStatusException(reservation.getStatus(), "cancel");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    /** Get reservations by customer */
    public List<Reservation> getReservationsByCustomer(Long customerId) {
        return reservationRepository.findByCustomerId(customerId);
    }

    /** Get reservations by status */
    public List<Reservation> getReservationsByStatus(ReservationStatus status) {
        return reservationRepository.findByStatus(status);
    }

    /** Mark reservation as completed */
    public void completeReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new InvalidReservationStatusException(reservation.getStatus(), "complete");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ValidationException("Cannot complete a cancelled reservation");
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        reservationRepository.save(reservation);
    }

    /** Get reservation by ID */
    public Reservation getReservationById(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    /**
     * Check availability of tables for a restaurant at a specific time.
     */
    public List<TableEntity> checkAvailability(Long restaurantId, LocalDateTime time, int guests) {
        // 1. Get all tables for the restaurant with sufficient capacity
        List<TableEntity> tables = tableRepository.findByRestaurantIdAndCapacityGreaterThanEqual(restaurantId, guests);

        // 2. Filter out tables that are already reserved at the given time
        return tables.stream()
                .filter(table -> {
                    final int MEAL_DURATION_MINUTES = 120;
                    LocalDateTime start = time.minusMinutes(MEAL_DURATION_MINUTES - 1);
                    LocalDateTime end = time.plusMinutes(MEAL_DURATION_MINUTES - 1);
                    List<Reservation> conflicts = reservationRepository
                            .findByTableIdAndReservationTimeBetween(table.getId(), start, end);

                    // Only consider active reservations (not cancelled)
                    List<Reservation> activeConflicts = conflicts.stream()
                            .filter(r -> r.getStatus() != ReservationStatus.CANCELLED)
                            .toList();

                    return activeConflicts.isEmpty();
                })
                .collect(java.util.stream.Collectors.toList());
    }
}
