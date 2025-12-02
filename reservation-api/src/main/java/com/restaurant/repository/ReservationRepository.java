package com.restaurant.repository;

import com.restaurant.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByCustomerId(Long customerId);
    
    Optional<Reservation> findByIdAndCustomerId(Long id, Long customerId);
    
    @Query("SELECT COUNT(r) > 0 FROM Reservation r " +
           "WHERE r.table.id = :tableId " +
           "AND r.status IN ('PENDING', 'CONFIRMED') " +
           "AND r.reservationTime >= :startTime " +
           "AND r.reservationTime < :endTime")
    boolean existsConflictingReservation(
            @Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.table.restaurant.id = :restaurantId " +
           "AND r.status IN ('PENDING', 'CONFIRMED') " +
           "AND DATE(r.reservationTime) = DATE(:date)")
    List<Reservation> findByRestaurantIdAndDate(
            @Param("restaurantId") Long restaurantId,
            @Param("date") LocalDateTime date);
}