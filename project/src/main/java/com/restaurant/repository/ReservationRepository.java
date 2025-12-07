package com.restaurant.repository;

import com.restaurant.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.reservationDate = :date " +
            "AND r.status IN ('PENDING', 'CONFIRMED')")
    List<Reservation> findActiveReservationsForTable(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date
    );

    @Query("SELECT COUNT(r) > 0 FROM Reservation r " +
            "WHERE r.table.id = :tableId " +
            "AND r.reservationDate = :date " +
            "AND r.reservationTime = :time " +
            "AND r.status IN ('PENDING', 'CONFIRMED')")
    boolean existsConflictingReservation(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time
    );

    List<Reservation> findByCustomerIdOrderByReservationDateDesc(Long customerId);
}