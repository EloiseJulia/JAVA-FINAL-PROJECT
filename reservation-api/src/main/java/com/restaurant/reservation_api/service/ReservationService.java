package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.ReservationRequest;
import com.restaurant.reservation_api.exception.*;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationService {

    private static final int DINING_DURATION_HOURS = 2;
    private static final String MSG_TABLE_NOT_FOUND = "Table not found";
    private static final String MSG_CUSTOMER_NOT_FOUND = "Customer not found";
    private static final String MSG_RESERVATION_NOT_FOUND = "Reservation not found";
    private static final String MSG_CANNOT_CANCEL = "Cannot cancel this reservation";
    private static final String MSG_CAPACITY_EXCEEDED = "Table capacity exceeded";
    private static final String MSG_TABLE_CONFLICT = "Table already booked for this time slot (Duration overlap)";
    private static final String MSG_OUTSIDE_HOURS = "Reservation time (including dining duration) is outside opening hours";

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;

    public ReservationService(ReservationRepository r, RestaurantTableRepository t, CustomerRepository c) {
        this.reservationRepository = r;
        this.tableRepository = t;
        this.customerRepository = c;
    }

    public Reservation createReservation(ReservationRequest request) {
        RestaurantTable table = tableRepository.findById(request.tableId())
                .orElseThrow(() -> new ResourceNotFoundException(MSG_TABLE_NOT_FOUND));

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException(MSG_CUSTOMER_NOT_FOUND));

        validateReservation(request, table);

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationTime(request.dateTime());
        reservation.setGuestCount(request.guestCount());
        reservation.setStatus(ReservationStatus.CONFIRMED);

        return reservationRepository.save(reservation);
    }

    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MSG_RESERVATION_NOT_FOUND));

        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
                reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException(MSG_CANNOT_CANCEL);
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MSG_RESERVATION_NOT_FOUND));
    }

    public List<Reservation> getReservationsByCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException(MSG_CUSTOMER_NOT_FOUND);
        }
        return reservationRepository.findByCustomerId(customerId);
    }

    public Reservation updateStatus(Long id, String statusStr) {
        Reservation reservation = getReservationById(id);
        try {
            ReservationStatus newStatus = ReservationStatus.valueOf(statusStr.toUpperCase());
            reservation.setStatus(newStatus);
            return reservationRepository.save(reservation);
        } catch (IllegalArgumentException e) {
            throw new com.restaurant.reservation_api.exception.BusinessException("Invalid status");
        }
    }

    private void validateReservation(ReservationRequest request, RestaurantTable table) {
        if (request.guestCount() > table.getCapacity()) {
            throw new ConflictException(MSG_CAPACITY_EXCEEDED);
        }

        checkOpeningHours(table.getRestaurant(), request.dateTime().toLocalTime());

        LocalDateTime startWindow = request.dateTime().minusHours(DINING_DURATION_HOURS);
        LocalDateTime endWindow = request.dateTime().plusHours(DINING_DURATION_HOURS);

        boolean hasConflict = reservationRepository.existsConflictingReservation(
                table.getId(),
                ReservationStatus.CANCELLED,
                startWindow,
                endWindow);

        if (hasConflict) {
            throw new ConflictException(MSG_TABLE_CONFLICT);
        }
    }

    private void checkOpeningHours(Restaurant restaurant, LocalTime requestTime) {
        LocalTime diningEndTime = requestTime.plusHours(DINING_DURATION_HOURS);

        if (requestTime.isBefore(restaurant.getOpeningTime()) ||
                diningEndTime.isAfter(restaurant.getClosingTime())) {
            throw new ConflictException(MSG_OUTSIDE_HOURS);
        }
    }
}