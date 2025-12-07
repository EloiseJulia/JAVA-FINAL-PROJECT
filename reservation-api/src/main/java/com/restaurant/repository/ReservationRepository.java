package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    @Query("SELECT r FROM Reservation r " +
           "LEFT JOIN FETCH r.customer " +
           "LEFT JOIN FETCH r.table t " +
           "LEFT JOIN FETCH t.restaurant " +
           "WHERE r.id = :id")
    java.util.Optional<Reservation> findByIdWithDetails(@Param("id") Long id);
    
    @Query("SELECT r FROM Reservation r " +
           "LEFT JOIN FETCH r.customer " +
           "LEFT JOIN FETCH r.table t " +
           "LEFT JOIN FETCH t.restaurant " +
           "WHERE r.customer.id = :customerId")
    List<Reservation> findByCustomerId(@Param("customerId") Long customerId);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationTime >= :startTime AND r.reservationTime < :endTime " +
           "AND r.status IN :statuses")
    List<Reservation> findConflictingReservations(
        @Param("tableId") Long tableId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("statuses") List<ReservationStatus> statuses
    );
    
    @Query("SELECT r FROM Reservation r " +
           "LEFT JOIN FETCH r.table t " +
           "LEFT JOIN FETCH t.restaurant " +
           "WHERE t.restaurant.id = :restaurantId " +
           "AND r.reservationTime >= :startOfDay AND r.reservationTime < :endOfDay")
    List<Reservation> findByRestaurantIdAndDate(
        @Param("restaurantId") Long restaurantId,
        @Param("startOfDay") LocalDateTime startOfDay,
        @Param("endOfDay") LocalDateTime endOfDay
    );
}

