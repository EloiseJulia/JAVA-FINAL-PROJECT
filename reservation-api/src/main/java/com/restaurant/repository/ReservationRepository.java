package com.restaurant.repository;

import com.restaurant.entity.Reservation;
import com.restaurant.entity.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Find all reservations for a table on a specific date
    List<Reservation> findByTableAndReservationDate(TableEntity table, LocalDate date);

    // Check for time overlap (core anti-double-booking query)
    @Query("""
            SELECT r FROM Reservation r
            WHERE r.table = :table
              AND r.reservationDate = :date
              AND r.status IN ('PENDING', 'CONFIRMED')
              AND (
                :startTime < r.reservationTime
                AND :endTime > r.reservationTime
              )
            """)
    List<Reservation> findOverlappingReservations(
            @Param("table") TableEntity table,
            @Param("date") LocalDate date,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}