package com.restaurant.reservation_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.restaurant.reservation_api.model.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    @Query("SELECT r FROM Reservation r " +
            "WHERE r.table.id = :tableId " +
            "AND r.reservationDate = :date " +
            "AND r.status != 'CANCELLED'")
    List<Reservation> findActiveReservationsByTableDate(@Param("tableId") Long tableId, @Param("date") LocalDate date);
}
