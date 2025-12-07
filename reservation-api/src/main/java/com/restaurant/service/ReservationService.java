package com.restaurant.service;

import com.restaurant.entity.*;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.NotFoundException;
import com.restaurant.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public Reservation createReservation(Long tableId, Long customerId,
            LocalDate date, LocalDateTime startTime,
            int guestCount) {

        TableEntity table = tableRepository.findById(tableId)
                .orElseThrow(() -> new NotFoundException("Table not found"));

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        // Check capacity
        if (guestCount > table.getCapacity()) {
            throw new ConflictException("Guest count exceeds table capacity");
        }

        // Assume 2-hour slot
        LocalDateTime endTime = startTime.plusHours(2);

        // Core anti-double-booking check
        List<Reservation> overlaps = reservationRepository.findOverlappingReservations(
                table, date, startTime, endTime);

        if (!overlaps.isEmpty()) {
            throw new ConflictException("Table already booked for this time slot");
        }

        Reservation reservation = new Reservation();
        reservation.setReservationDate(date);
        reservation.setReservationTime(startTime);
        reservation.setGuestCount(guestCount);
        reservation.setStatus(Reservation.Status.PENDING);
        reservation.setCustomer(customer);
        reservation.setTable(table);

        return reservationRepository.save(reservation);
    }
}