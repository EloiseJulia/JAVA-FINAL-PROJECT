package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("SELECT r FROM Reservation r " +
                        "WHERE r.table.id = :tableId " +
                        "AND r.status <> :excludedStatus " +
                        "AND r.reservationTime >= :startWindow " +
                        "AND r.reservationTime <= :endWindow")
        List<Reservation> findPotentialConflictsForTable(
                        @Param("tableId") Long tableId,
                        @Param("excludedStatus") ReservationStatus excludedStatus,
                        @Param("startWindow") LocalDateTime startWindow,
                        @Param("endWindow") LocalDateTime endWindow);

        @Query("SELECT r FROM Reservation r " +
                        "WHERE r.table.restaurant.id = :restaurantId " +
                        "AND r.status <> :excludedStatus " +
                        "AND r.reservationTime >= :startWindow " +
                        "AND r.reservationTime <= :endWindow")
        List<Reservation> findPotentialConflictsForRestaurant(
                        @Param("restaurantId") Long restaurantId,
                        @Param("excludedStatus") ReservationStatus excludedStatus,
                        @Param("startWindow") LocalDateTime startWindow,
                        @Param("endWindow") LocalDateTime endWindow);

        List<Reservation> findByCustomerId(Long customerId);
}