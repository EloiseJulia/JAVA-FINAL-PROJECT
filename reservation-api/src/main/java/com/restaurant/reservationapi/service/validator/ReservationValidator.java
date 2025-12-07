package com.restaurant.reservationapi.service.validator;

import com.restaurant.reservationapi.config.AppConstraints;
import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.exception.ValidationException;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Component
public class ReservationValidator {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TableRepository tableRepository;

    public void validateReservationRequest(CreateReservationRequest request) {
        if (request.getReservationTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot create a reservation in the past.");
        }
    }

    public void validateBusinessRules(CreateReservationRequest request, DiningTable table) {
        validateCapacity(request, table);
        validateOpeningHours(request, table);
        validateTimeConflict(request, table);
    }

    public void validateCapacity(CreateReservationRequest request, DiningTable table) {
        if (request.getNumberOfGuests() > table.getCapacity()) {
            throw new ConflictException("Guest count exceeds table capacity. Table capacity: " + table.getCapacity());
        }
    }

    public void validateOpeningHours(CreateReservationRequest request, DiningTable table) {
        Restaurant restaurant = table.getRestaurant();
        LocalTime reservationTime = request.getReservationTime().toLocalTime();
        LocalTime reservationEndTime = reservationTime.plusHours(AppConstraints.RESERVATION_DURATION_HOURS);

        if (reservationTime.isBefore(restaurant.getOpeningTime()) ||
                reservationEndTime.isAfter(restaurant.getClosingTime())) {
            throw new ConflictException("Reservation time is outside restaurant operating hours. Hours: " +
                    restaurant.getOpeningTime() + " - " + restaurant.getClosingTime());
        }
    }

    public void validateTimeConflict(CreateReservationRequest request, DiningTable table) {
        LocalDateTime startTime = request.getReservationTime();
        LocalDateTime endTime = startTime.plusHours(AppConstraints.RESERVATION_DURATION_HOURS);

        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                table.getId(), startTime, endTime,
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));

        if (!conflicts.isEmpty()) {
            throw new ConflictException("This table is already booked for the selected time slot.");
        }
    }

    public void validateReservationForConfirmation(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Only PENDING reservations can be confirmed. Current status: " + reservation.getStatus());
        }
    }

    public void validateReservationForCompletion(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only CONFIRMED reservations can be completed. Current status: " + reservation.getStatus());
        }
    }

    public void validateCancellation(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled.");
        }
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Completed reservations cannot be cancelled.");
        }
    }

    public void validateTableExists(Long tableId) {
        if (!tableRepository.existsById(tableId)) {
            throw new ResourceNotFoundException("Dining table not found, ID: " + tableId);
        }
    }

    public void validateCustomerExists(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found, ID: " + customerId);
        }
    }
}