package com.restaurant.repository;

import com.restaurant.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // IMPORTANT: Custom query for double-booking check.
    // Conflict exists if: (newEndTime > existingStartTime) AND (newStartTime <
    // existingEndTime)
    @Query("SELECT r FROM Reservation r " +
            "WHERE r.table.id = :tableId AND r.status IN ('PENDING', 'CONFIRMED') " +
            "AND (r.endTime > :startTime AND r.startTime < :endTime)")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    // Find all reservations for a specific customer, ordered by start time
    // descending
    List<Reservation> findByCustomerIdOrderByStartTimeDesc(Long customerId);
}
