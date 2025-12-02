package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Reservation.
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Find reservations for a specific table within a time range
    List<Reservation> findByTableIdAndReservationTimeBetween(Long tableId, LocalDateTime start, LocalDateTime end);

    // Find reservations by customer
    List<Reservation> findByCustomerId(Long customerId);

    // Find reservations by status
    List<Reservation> findByStatus(ReservationStatus status);

    // Find reservations by table and exact time
    List<Reservation> findByTableIdAndReservationTime(Long tableId, LocalDateTime reservationTime);
}
