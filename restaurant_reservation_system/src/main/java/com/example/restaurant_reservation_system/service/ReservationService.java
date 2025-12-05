package com.example.restaurant_reservation_system.service;

import com.example.restaurant_reservation_system.exception.BusinessException;
import com.example.restaurant_reservation_system.exception.NotFoundException;
import com.example.restaurant_reservation_system.model.*;
import com.example.restaurant_reservation_system.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class ReservationService {

    public static final int DEFAULT_SLOT_MINUTES = 120; // 默认预订时长：2小时

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final TableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            TableRepository tableRepository,
            RestaurantRepository restaurantRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public Reservation createReservation(
            Long customerId,
            Long tableId,
            LocalDateTime reservationTime,
            int numberOfGuests) {

        validateFutureTime(reservationTime);
        Customer customer = getCustomer(customerId);
        Table table = getTable(tableId);
        Restaurant restaurant = table.getRestaurant();

        validateCapacity(numberOfGuests, table.getCapacity());
        validateOpeningHours(reservationTime, restaurant);

        LocalDateTime endTime = reservationTime.plusMinutes(DEFAULT_SLOT_MINUTES);
        validateNoConflict(tableId, reservationTime, endTime);

        Reservation reservation = new Reservation(customer, table, reservationTime, numberOfGuests, endTime);
        reservation.setStatus(Reservation.Status.PENDING); // 可改为 CONFIRMED 如果无需审核
        return reservationRepository.save(reservation);
    }

    public Reservation cancelReservation(Long reservationId) {
        Reservation reservation = getReservation(reservationId);
        if (reservation.getStatus() != Reservation.Status.PENDING &&
                reservation.getStatus() != Reservation.Status.CONFIRMED) {
            throw new BusinessException("Only PENDING or CONFIRMED reservations can be cancelled");
        }
        reservation.setStatus(Reservation.Status.CANCELLED);
        return reservationRepository.save(reservation);
    }

    public List<Reservation> getCustomerReservations(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new NotFoundException("Customer not found with ID: " + customerId);
        }
        return reservationRepository.findByCustomerIdAndStatusNot(customerId, Reservation.Status.CANCELLED);
    }

    // --- auxiliary method ---

    private void validateFutureTime(LocalDateTime time) {
        if (time.isBefore(LocalDateTime.now())) {
            throw new BusinessException("Reservation time cannot be in the past");
        }
    }

    private void validateCapacity(int guests, int tableCapacity) {
        if (guests > tableCapacity) {
            throw new BusinessException("Number of guests exceeds table capacity");
        }
    }

    private void validateOpeningHours(LocalDateTime reservationTime, Restaurant restaurant) {
        LocalTime time = reservationTime.toLocalTime();
        LocalTime open = restaurant.getOpeningTime();
        LocalTime close = restaurant.getClosingTime();

        if (open == null || close == null) {
            return; // If no business hours are set, skip the verification.
        }

        if (time.isBefore(open) || time.isAfter(close.minusMinutes(DEFAULT_SLOT_MINUTES))) {
            throw new BusinessException("Reservation must be within restaurant opening hours");
        }
    }

    private void validateNoConflict(Long tableId, LocalDateTime start, LocalDateTime end) {
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(tableId, start, end);
        if (!conflicts.isEmpty()) {
            throw new BusinessException("The table is already booked during this time slot");
        }
    }

    private Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found"));
    }

    private Table getTable(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Table not found"));
    }

    private Reservation getReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation not found"));
    }
}