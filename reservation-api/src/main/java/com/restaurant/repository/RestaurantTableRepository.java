// repository/RestaurantTableRepository.java
package com.restaurant.repository;

import com.restaurant.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByRestaurantId(Long restaurantId);

    Optional<RestaurantTable> findByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);
    List<RestaurantTable> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, int capacity);
    List<RestaurantTable> findByRestaurantIdAndCapacityBetween(Long restaurantId, int minCapacity, int maxCapacity);
    
    @Query("SELECT t FROM RestaurantTable t " +
           "WHERE t.restaurant.id = :restaurantId " +
           "AND t.id NOT IN (" +
           "    SELECT r.table.id FROM Reservation r " +
           "    WHERE r.reservationTime BETWEEN :startTime AND :endTime " +
           "    AND r.status IN ('PENDING', 'CONFIRMED')" +
           ")")
    List<RestaurantTable> findAvailableTables(
            @Param("restaurantId") Long restaurantId,
            @Param("startTime") java.time.LocalDateTime startTime,
            @Param("endTime") java.time.LocalDateTime endTime);
    
    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);
    
    long countByRestaurantId(Long restaurantId);
    
    List<RestaurantTable> findByRestaurantIdOrderByCapacityDesc(Long restaurantId);
}