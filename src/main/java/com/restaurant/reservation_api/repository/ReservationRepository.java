package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByCustomerCustomerId(Long customerId);
    
    List<Reservation> findByDiningTableTableId(Integer tableId);
    
    List<Reservation> findByDiningTableRestaurantRestaurantId(Integer restaurantId);
    
    @Query("SELECT r FROM Reservation r WHERE r.diningTable.tableId = :tableId AND r.reservationTime BETWEEN :startTime AND :endTime")
    List<Reservation> findByTableIdAndTimeRange(@Param("tableId") Integer tableId, 
                                               @Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT r FROM Reservation r WHERE r.diningTable.tableId = :tableId AND r.reservationTime >= :startDate AND r.reservationTime < :endDate")
    List<Reservation> findByTableIdAndDateRange(@Param("tableId") Integer tableId,
                                               @Param("startDate") LocalDateTime startDate,
                                               @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT r FROM Reservation r WHERE r.diningTable.restaurant.restaurantId = :restaurantId AND r.reservationTime BETWEEN :startTime AND :endTime")
    List<Reservation> findByRestaurantIdAndTimeRange(@Param("restaurantId") Integer restaurantId,
                                                    @Param("startTime") LocalDateTime startTime,
                                                    @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT r FROM Reservation r WHERE r.diningTable = :table AND r.reservationTime BETWEEN :startTime AND :endTime AND r.reservationStatus IN ('PENDING', 'CONFIRMED')")
    List<Reservation> findConflictingReservations(@Param("table") DiningTable table,
                                                 @Param("startTime") LocalDateTime startTime,
                                                 @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT r FROM Reservation r WHERE r.diningTable.restaurant.restaurantId = :restaurantId AND r.reservationTime >= :startOfDay AND r.reservationTime < :endOfDay")
    List<Reservation> findByRestaurantIdAndDate(@Param("restaurantId") Integer restaurantId,
                                               @Param("startOfDay") LocalDateTime startOfDay,
                                               @Param("endOfDay") LocalDateTime endOfDay);
    
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.diningTable.restaurant.restaurantId = :restaurantId AND r.reservationTime BETWEEN :startTime AND :endTime")
    long countByRestaurantIdAndTimeRange(@Param("restaurantId") Integer restaurantId,
                                        @Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT r FROM Reservation r WHERE r.reservationStatus IN ('PENDING', 'CONFIRMED') AND r.reservationTime < :currentTime")
    List<Reservation> findOverdueReservations(@Param("currentTime") LocalDateTime currentTime);
}