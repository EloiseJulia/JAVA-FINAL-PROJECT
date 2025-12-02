package com.restaurant.repository;

import com.restaurant.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TableRepository extends JpaRepository<RestaurantTable, Long> {
    
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
    
    @Query("SELECT t FROM RestaurantTable t " +
           "WHERE t.restaurant.id = :restaurantId " +
           "AND t.capacity >= :guests " +
           "AND t.id NOT IN (" +
           "   SELECT r.table.id FROM Reservation r " +
           "   WHERE r.table.restaurant.id = :restaurantId " +
           "   AND r.status IN ('PENDING', 'CONFIRMED') " +
           "   AND r.reservationTime >= :startTime " +
           "   AND r.reservationTime < :endTime" +
           ") " +
           "ORDER BY t.capacity ASC")
    List<RestaurantTable> findAvailableTables(
            @Param("restaurantId") Long restaurantId,
            @Param("guests") Integer guests,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}