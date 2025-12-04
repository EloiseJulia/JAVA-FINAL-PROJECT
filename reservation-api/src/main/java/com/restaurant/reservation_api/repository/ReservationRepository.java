package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

        @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
                        "FROM Reservation r " +
                        "WHERE r.table.id = :tableId " +
                        "AND r.status <> :status " +
                        "AND r.reservationTime > :startWindow " +
                        "AND r.reservationTime < :endWindow")
        boolean existsConflictingReservation(
                        @Param("tableId") Long tableId,
                        @Param("status") ReservationStatus status,
                        @Param("startWindow") LocalDateTime startWindow,
                        @Param("endWindow") LocalDateTime endWindow);

        @Query("SELECT r.table.id FROM Reservation r " +
                        "WHERE r.table.restaurant.id = :restaurantId " +
                        "AND r.status <> :status " +
                        "AND r.reservationTime > :startWindow " +
                        "AND r.reservationTime < :endWindow")
        List<Long> findBookedTableIds(
                        @Param("restaurantId") Long restaurantId,
                        @Param("status") ReservationStatus status,
                        @Param("startWindow") LocalDateTime startWindow,
                        @Param("endWindow") LocalDateTime endWindow);

        List<Reservation> findByCustomerId(Long customerId);
}