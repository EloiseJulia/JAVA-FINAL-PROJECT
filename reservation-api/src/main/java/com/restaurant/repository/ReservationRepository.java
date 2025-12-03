package com.restaurant.repository;

import com.restaurant.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByCustomerIdOrderByReservationTimeDesc(Long customerId);

    @Query("SELECT r FROM Reservation r " +
            "WHERE r.diningTable.id = :tableId " +
            "AND r.status IN ('PENDING', 'CONFIRMED') " +
            "AND r.reservationTime >= :start " +
            "AND r.reservationTime < :end")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("SELECT r FROM Reservation r " +
            "WHERE r.diningTable.restaurant.id = :restaurantId " +
            "AND r.reservationTime BETWEEN :dayStart AND :dayEnd " +
            "AND r.status IN ('PENDING', 'CONFIRMED')")
    List<Reservation> findAllActiveReservationsForRestaurant(
            @Param("restaurantId") Long restaurantId,
            @Param("dayStart") LocalDateTime dayStart,
            @Param("dayEnd") LocalDateTime dayEnd);
}