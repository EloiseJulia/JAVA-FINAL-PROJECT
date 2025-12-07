package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

        List<Reservation> findByCustomerId(Long customerId);

        @Query("SELECT r FROM Reservation r " +
                        "WHERE r.table.id = :tableId " +
                        "AND r.status != 'CANCELLED' " +
                        "AND (" +
                        "   (r.reservationTime < :endTime AND r.reservationTime >= :startTime)" +
                        ")")
        List<Reservation> findConflictingReservations(
                        @Param("tableId") Long tableId,
                        @Param("startTime") LocalDateTime startTime,
                        @Param("endTime") LocalDateTime endTime);
}