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
    List<Reservation> findByCustomerId(Long customerId);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.status IN :statuses " +
           "AND r.reservationTime >= :startTime " +
           "AND r.reservationTime < :endTime")
    List<Reservation> findConflictingReservations(
        @Param("tableId") Long tableId,
        @Param("statuses") List<ReservationStatus> statuses,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId " +
           "AND DATE(r.reservationTime) = DATE(:date)")
    List<Reservation> findByRestaurantIdAndDate(
        @Param("restaurantId") Long restaurantId,
        @Param("date") LocalDateTime date
    );
}

