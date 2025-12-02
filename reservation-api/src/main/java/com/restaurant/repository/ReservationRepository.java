package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Reservation.
 */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Check overlapping reservations
    List<Reservation> findByTableIdAndReservationTimeBetween(Long tableId, LocalDateTime start, LocalDateTime end);

    // Check overlapping reservations
    List<Reservation> findByCustomerId(Long customerId);

    // Filter by status
    List<Reservation> findByStatus(ReservationStatus status);

    // Check exact same datetime
    List<Reservation> findByTableIdAndReservationTime(Long tableId, LocalDateTime reservationTime);

    // Cancel reservation accurately by customer and table
    Optional<Reservation> findByCustomerIdAndTableId(Long customerId, Long tableId);
}
