package com.alex.restaurant.service;

import com.alex.restaurant.dto.request.ReservationCreateRequest;
import com.alex.restaurant.dto.response.ReservationResponse;
import com.alex.restaurant.entity.*;
import com.alex.restaurant.exception.*;
import com.alex.restaurant.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationService {
    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private CustomerRepository customerRepository;

    private static final int DEFAULT_DURATION_MINUTES = 120;

    public ReservationResponse createReservation(ReservationCreateRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found ID: " + request.getCustomerId()));
        Table table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found ID: " + request.getTableId()));

        checkCapacity(request.getGuests(), table.getCapacity());
        LocalTime endTime = request.getStartTime().plusMinutes(DEFAULT_DURATION_MINUTES);
        checkPast(request.getDate(), request.getStartTime());
        checkOverlap(table.getId(), request.getDate(), request.getStartTime(), endTime);
        checkHours(request.getStartTime(), endTime, table.getRestaurant());

        Reservation res = Reservation.builder()
                .customer(customer)
                .table(table)
                .date(request.getDate())
                .startTime(request.getStartTime())
                .durationMinutes(DEFAULT_DURATION_MINUTES)
                .guests(request.getGuests())
                .status(ReservationStatus.PENDING)
                .build();
        res = reservationRepository.save(res);

        return ReservationResponse.builder()
                .id(res.getId())
                .date(res.getDate())
                .startTime(res.getStartTime())
                .status(res.getStatus())
                .guests(res.getGuests())
                .tableNumber(table.getTableNumber())
                .customerName(customer.getFirstName() + " " + customer.getLastName())
                .build();
    }

    // FIXED: Private method for Rule 2 (<5 lines)
    private void checkCapacity(int guests, int capacity) {
        if (guests > capacity) {
            throw new InvalidReservationException("Guests (" + guests + ") exceed table capacity (" + capacity + ")");
        }
    }

    // FIXED: Private method for Rule 4 (<5 lines)
    private void checkPast(LocalDate date, LocalTime startTime) {
        LocalDateTime startDt = LocalDateTime.of(date, startTime);
        if (startDt.isBefore(LocalDateTime.now())) {
            throw new InvalidReservationException("Cannot book in the past: " + startDt);
        }
    }

    // FIXED: Private method for Rule 1 (<15 lines, Java filter)
    private void checkOverlap(Long tableId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<Reservation> existingReservations = reservationRepository.findAllByTableIdAndDate(tableId, date);
        for (Reservation existing : existingReservations) {
            if (existing.getStatus() != ReservationStatus.CANCELLED) {
                LocalTime existingEndTime = existing.getStartTime().plusMinutes(existing.getDurationMinutes());
                if (startTime.isBefore(existingEndTime) && endTime.isAfter(existing.getStartTime())) {
                    throw new DoubleBookingException("Table overlaps at " + startTime);
                }
            }
        }
    }

    // FIXED: Private method for Rule 3 (<5 lines) - Add
    // startTime.isAfter(openingEnd) to catch late start
    private void checkHours(LocalTime startTime, LocalTime endTime, Restaurant restaurant) {
        if (startTime.isBefore(restaurant.getOpeningStart()) || startTime.isAfter(restaurant.getOpeningEnd())
                || endTime.isAfter(restaurant.getOpeningEnd())) {
            throw new InvalidReservationException(
                    "Outside hours: " + restaurant.getOpeningStart() + " - " + restaurant.getOpeningEnd());
        }
    }

    public void cancelReservation(Long id) {
        Reservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found ID: " + id));
        if (res.getStatus() != ReservationStatus.PENDING && res.getStatus() != ReservationStatus.CONFIRMED) {
            throw new InvalidReservationException("Can only cancel PENDING or CONFIRMED reservations");
        }
        res.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(res);
    }
}