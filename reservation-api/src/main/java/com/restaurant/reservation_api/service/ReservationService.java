package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.ReservationRequest;
import com.restaurant.reservation_api.exception.*;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationService {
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
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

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
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
                reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel this reservation");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    public List<Reservation> getReservationsByCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }
        return reservationRepository.findByCustomerId(customerId);
    }

    private void validateReservation(ReservationRequest request, RestaurantTable table) {
        if (request.guestCount() > table.getCapacity()) {
            throw new ConflictException("Table capacity exceeded");
        }

        checkOpeningHours(table.getRestaurant(), request.dateTime().toLocalTime());

        if (!isTimeSlotAvailable(table, request)) {
            throw new ConflictException("Table already booked for this time");
        }
    }

    private void checkOpeningHours(Restaurant restaurant, LocalTime requestTime) {
        if (requestTime.isBefore(restaurant.getOpeningTime()) ||
                requestTime.isAfter(restaurant.getClosingTime())) {
            throw new ConflictException("Reservation time is outside opening hours");
        }
    }

    private boolean isTimeSlotAvailable(RestaurantTable table, ReservationRequest request) {
        List<Reservation> conflicts = reservationRepository.findByTableIdAndReservationTimeAndStatusNot(
                table.getId(),
                request.dateTime(),
                ReservationStatus.CANCELLED);
        return conflicts.isEmpty();
    }
}