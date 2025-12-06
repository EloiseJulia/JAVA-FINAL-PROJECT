package com.restaurant.repository;

import com.restaurant.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.reservationDate = :date " +
            "AND r.reservationTime = :time " +
            "AND r.status != 'CANCELLED'")
    Optional<Reservation> findConflictReservation(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time
    );
}
