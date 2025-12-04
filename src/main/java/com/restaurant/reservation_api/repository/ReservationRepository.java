package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByCustomerId(Long customerId);
    
    List<Reservation> findByTableId(Long tableId);
    
    List<Reservation> findByTableRestaurantId(Long restaurantId);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId AND r.reservationTime BETWEEN :startTime AND :endTime")
    List<Reservation> findByTableIdAndTimeRange(@Param("tableId") Long tableId, 
                                               @Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId AND r.reservationTime >= :startDate AND r.reservationTime < :endDate")
    List<Reservation> findByTableIdAndDateRange(@Param("tableId") Long tableId,
                                               @Param("startDate") LocalDateTime startDate,
                                               @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId AND r.reservationTime BETWEEN :startTime AND :endTime")
    List<Reservation> findByRestaurantIdAndTimeRange(@Param("restaurantId") Long restaurantId,
                                                    @Param("startTime") LocalDateTime startTime,
                                                    @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT r FROM Reservation r WHERE r.table = :table AND r.reservationTime BETWEEN :startTime AND :endTime AND r.status IN ('PENDING', 'CONFIRMED')")
    List<Reservation> findConflictingReservations(@Param("table") RestaurantTable table,
                                                 @Param("startTime") LocalDateTime startTime,
                                                 @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId AND r.reservationTime >= :startOfDay AND r.reservationTime < :endOfDay")
    List<Reservation> findByRestaurantIdAndDate(@Param("restaurantId") Long restaurantId,
                                               @Param("startOfDay") LocalDateTime startOfDay,
                                               @Param("endOfDay") LocalDateTime endOfDay);
    
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.table.restaurant.id = :restaurantId AND r.reservationTime BETWEEN :startTime AND :endTime")
    long countByRestaurantIdAndTimeRange(@Param("restaurantId") Long restaurantId,
                                        @Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT r FROM Reservation r WHERE r.status IN ('PENDING', 'CONFIRMED') AND r.reservationTime < :currentTime")
    List<Reservation> findOverdueReservations(@Param("currentTime") LocalDateTime currentTime);
}