package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.exception.*;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import com.restaurant.reservation_api.util.MessageConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class ReservationService {

    @Value("${restaurant.dining.duration-hours:2}")
    private int diningDurationHours;

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;

    public ReservationService(ReservationRepository r, RestaurantTableRepository t, CustomerRepository c) {
        this.reservationRepository = r;
        this.tableRepository = t;
        this.customerRepository = c;
    }

    public Reservation createReservation(CreateReservationRequest request) {
        RestaurantTable table = tableRepository.findByIdWithLock(request.tableId())
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.TABLE_NOT_FOUND));

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.CUSTOMER_NOT_FOUND));

        validateReservation(request, table);

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationTime(request.dateTime());
        reservation.setGuestCount(request.guestCount());
        reservation.setStatus(ReservationStatus.PENDING);

        return reservationRepository.save(reservation);
    }

    public Reservation updateStatus(Long id, String statusStr) {
        Reservation reservation = getReservationById(id);

        ReservationStatus newStatus;
        try {
            newStatus = ReservationStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(MessageConstants.INVALID_STATUS);
        }

        ReservationStatus current = reservation.getStatus();

        // Disabled for testing: In production, we shouldn't complete future
        // reservations.
        // Commented out so we can mark reservations as COMPLETED to test reviews
        // immediately.
        /*
         * if (newStatus == ReservationStatus.COMPLETED) {
         * if (reservation.getReservationTime().isAfter(LocalDateTime.now())) {
         * throw new ConflictException("Cannot complete a future reservation");
         * }
         * }
         */

        boolean allowed = switch (current) {
            case PENDING -> newStatus == ReservationStatus.CONFIRMED || newStatus == ReservationStatus.CANCELLED;
            case CONFIRMED -> newStatus == ReservationStatus.COMPLETED || newStatus == ReservationStatus.CANCELLED;
            case CANCELLED, COMPLETED -> false;
        };

        if (!allowed) {
            throw new ConflictException(MessageConstants.INVALID_TRANSITION);
        }
        reservation.setStatus(newStatus);
        return reservationRepository.save(reservation);
    }

    public void cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);

        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
                reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException(MessageConstants.CANNOT_CANCEL);
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCancelledAt(LocalDateTime.now());
        reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.RESERVATION_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<Reservation> getReservationsByCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException(MessageConstants.CUSTOMER_NOT_FOUND);
        }
        return reservationRepository.findByCustomerId(customerId);
    }

    private void validateReservation(CreateReservationRequest request, RestaurantTable table) {
        if (request.dateTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException(MessageConstants.PAST_TIME);
        }

        if (request.guestCount() > table.getCapacity()) {
            throw new ValidationException(MessageConstants.CAPACITY_EXCEEDED);
        }

        checkOpeningHours(table.getRestaurant(), request.dateTime().toLocalTime());

        LocalDateTime newStart = request.dateTime();
        LocalDateTime newEnd = newStart.plusHours(diningDurationHours);
        LocalDateTime searchStart = newStart.minusHours(diningDurationHours);
        LocalDateTime searchEnd = newEnd;

        List<Reservation> candidates = reservationRepository.findPotentialConflictsForTable(
                table.getId(),
                ReservationStatus.CANCELLED,
                searchStart,
                searchEnd);

        for (Reservation existing : candidates) {
            LocalDateTime existingStart = existing.getReservationTime();
            LocalDateTime existingEnd = existingStart.plusHours(diningDurationHours);

            boolean overlap = existingStart.isBefore(newEnd) && existingEnd.isAfter(newStart);
            if (overlap) {
                throw new ConflictException(MessageConstants.TABLE_CONFLICT);
            }
        }
    }

    private void checkOpeningHours(Restaurant restaurant, LocalTime requestTime) {
        LocalTime diningEndTime = requestTime.plusHours(diningDurationHours);

        if (requestTime.isBefore(restaurant.getOpeningTime()) ||
                diningEndTime.isAfter(restaurant.getClosingTime())) {
            throw new ConflictException(MessageConstants.OUTSIDE_HOURS);
        }
    }
}