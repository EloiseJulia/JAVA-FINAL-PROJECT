package com.alex.restaurant.repository;

import com.alex.restaurant.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.alex.restaurant.entity.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    // Custom query for overlapping reservations (business rule: no double-booking)
    @Query("SELECT r FROM Reservation r WHERE r.table = :table AND r.date = :date AND r.status != 'CANCELLED' " +
           "AND (:startTime < (r.startTime.plusMinutes(r.durationMinutes)) AND r.startTime < :endTime)")
    List<Reservation> findOverlappingReservations(@Param("table") Table table,  // Assume Table entity exists
                                                  @Param("date") LocalDate date,
                                                  @Param("startTime") LocalTime startTime,
                                                  @Param("endTime") LocalTime endTime);
}