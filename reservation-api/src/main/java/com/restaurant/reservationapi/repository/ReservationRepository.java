package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByStatus(ReservationStatus status);

    // Proper interval overlap detection: two time ranges overlap if
    // (newStart < existingEnd) AND (newEnd > existingStart)
    // This prevents double-booking by checking if ANY part of the new reservation
    // overlaps with existing reservations (including their 2-hour duration)
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.status IN ('PENDING', 'CONFIRMED') " +
            "AND :startTime < FUNCTION('DATEADD', HOUR, 2, r.reservationTime) " +
            "AND :endTime > r.reservationTime")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.status IN ('PENDING', 'CONFIRMED') " +
            "AND :startTime < FUNCTION('DATEADD', HOUR, 2, r.reservationTime) " +
            "AND :endTime > r.reservationTime " +
            "AND r.id != :excludeId")
    List<Reservation> findConflictingReservationsExcludingId(
            @Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("excludeId") Long excludeId);
}
