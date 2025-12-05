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
        // Fetch entities
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found ID: " + request.getCustomerId()));
        Table table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found ID: " + request.getTableId()));

        // Rule 2: Capacity check
        if (request.getGuests() > table.getCapacity()) {
            throw new InvalidReservationException(
                    "Guests (" + request.getGuests() + ") exceed table capacity (" + table.getCapacity() + ")");
        }

        // Time calc
        LocalDateTime startDt = LocalDateTime.of(request.getDate(), request.getStartTime());
        LocalTime endTime = request.getStartTime().plusMinutes(DEFAULT_DURATION_MINUTES);

        // Rule 4: No past
        if (startDt.isBefore(LocalDateTime.now())) {
            throw new InvalidReservationException("Cannot book in the past: " + startDt);
        }

        // Rule 1: No double-booking (FIXED: Use findAllByTableIdAndDate + Java filter -
        // no JPQL issues)
        List<Reservation> existingReservations = reservationRepository.findAllByTableIdAndDate(table.getId(),
                request.getDate());
        LocalTime proposedEndTime = request.getStartTime().plusMinutes(DEFAULT_DURATION_MINUTES);
        for (Reservation existing : existingReservations) {
            if (existing.getStatus() != ReservationStatus.CANCELLED) {
                LocalTime existingEndTime = existing.getStartTime().plusMinutes(existing.getDurationMinutes());
                if (request.getStartTime().isBefore(existingEndTime)
                        && proposedEndTime.isAfter(existing.getStartTime())) {
                    throw new DoubleBookingException(
                            "Table " + table.getTableNumber() + " overlaps at " + request.getStartTime());
                }
            }
        }

        // Rule 3: Opening hours
        Restaurant restaurant = table.getRestaurant();
        if (request.getStartTime().isBefore(restaurant.getOpeningStart())
                || endTime.isAfter(restaurant.getOpeningEnd())) {
            throw new InvalidReservationException(
                    "Outside hours: " + restaurant.getOpeningStart() + " - " + restaurant.getOpeningEnd());
        }

        // Save (use builder for clean code)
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

        // DTO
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