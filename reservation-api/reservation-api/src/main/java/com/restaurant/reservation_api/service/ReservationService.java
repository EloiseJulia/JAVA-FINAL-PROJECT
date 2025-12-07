package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.repository.reservation_api.ReservationRepository;
import com.restaurant.repository.reservation_api.TableRepository;
import com.restaurant.exception.reservation_api.ConflictException;
import com.restaurant.exception.reservation_api.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private TableRepository tableRepository;

    // Create a new reservation
    public Reservation createReservation(Reservation reservation) {
        // Check if the table exists
        if (reservation.getTable() == null) {
            throw new ValidationException("Table is required for the reservation.");
        }

        // Check if the reservation time is in the future
        LocalDateTime reservationTime = reservation.getReservationTime();
        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot reserve for past dates.");
        }

        // Check if there are conflicting reservations for the table at the same time
        List<Reservation> conflictingReservations = reservationRepository
                .findByTableIdAndReservationTime(reservation.getTable().getId(), reservationTime);
        if (!conflictingReservations.isEmpty()) {
            throw new ConflictException("The table is already reserved for the selected time.");
        }

        // Check if the number of guests exceeds the table's capacity
        if (reservation.getNumberOfGuests() > reservation.getTable().getCapacity()) {
            throw new ValidationException("Number of guests exceeds table capacity.");
        }

        // Save the reservation to the database
        return reservationRepository.save(reservation);
    }

    // Get reservation by ID
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id).orElseThrow(() -> new RuntimeException("Reservation not found"));
    }

    // Cancel an existing reservation
    public void cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);
        // Reservations that are completed cannot be cancelled
        if ("COMPLETED".equals(reservation.getStatus())) {
            throw new ConflictException("Cannot cancel a completed reservation.");
        }
        reservationRepository.delete(reservation);
    }

    // Get all reservations for a customer
    public List<Reservation> getCustomerReservations(Long customerId) {
        return reservationRepository.findByCustomerId(customerId);
    }
}
