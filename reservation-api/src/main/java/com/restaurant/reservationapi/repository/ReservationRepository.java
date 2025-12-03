package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByTableAndDate(DiningTable table, LocalDate date);

    @Query("SELECT r FROM Reservation r WHERE r.table = :table AND r.date = :date AND r.time = :time AND r.status != :excludedStatus")
    List<Reservation> findConflicts(@Param("table") DiningTable table,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time,
            @Param("excludedStatus") ReservationStatus excludedStatus);

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByTableIdAndDate(Long tableId, LocalDate date);

    List<Reservation> findByStatus(ReservationStatus status);
}
