package com.restaurant.service;

import com.restaurant.exception.*;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.TableEntity;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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
            throw new ValidationException("Table capacity is not enough");
        }

        // 4) Check time conflict
        LocalDateTime start = time.minusMinutes(59);
        LocalDateTime end = time.plusMinutes(59);
        List<Reservation> conflicts = reservationRepository.findByTableIdAndReservationTimeBetween(tableId, start, end);

        if (!conflicts.isEmpty()) {
            throw new ConflictException("Table is already reserved at this time");
        }

        // 5) Create reservation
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
            throw new ValidationException("Cannot cancel a completed reservation");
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
            throw new ValidationException("Cannot complete a cancelled reservation");
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        reservationRepository.save(reservation);
    }
}
