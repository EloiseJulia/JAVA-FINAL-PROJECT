package com.restaurant.reservation_api.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.entity.Reservation;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.status IN ('PENDING', 'CONFIRMED') " +
           "AND (TIMESTAMPADD(MINUTE, 90, r.reservationTime) > :newStartTime) " +
           "AND (r.reservationTime < :newEndTime)")
     List<Reservation> findOverlappingReservations(
        @Param("tableId") Long tableId, 
        @Param("newStartTime") LocalDateTime newStartTime, 
        @Param("newEndTime") LocalDateTime newEndTime
    );

    List<Reservation> findByRestaurantIdAndReservationTimeBetween(
        Long restaurantId, 
        LocalDateTime startTime, 
        LocalDateTime endTime
    );
}