package com.resturant.reservation_api.repository;

import com.resturant.reservation_api.model.Table;
import com.resturant.reservation_api.model.enums.TableStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TableRepository extends JpaRepository<Table, Long> {
    
    // Find all tables by restaurant ID
    List<Table> findByRestaurantId(Long restaurantId);
    
    // Find tables by restaurant ID and status
    List<Table> findByRestaurantIdAndStatus(Long restaurantId, TableStatus status);
    
    // Find table by restaurant ID and table number
    Optional<Table> findByRestaurantIdAndTableNumber(Long restaurantId, int tableNumber);
    
    // Check if table number already exists in restaurant
    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, int tableNumber);
    
    // Find tables by capacity and status
    List<Table> findByCapacityGreaterThanEqualAndStatus(int capacity, TableStatus status);
    
    // Find available tables in restaurant by minimum capacity
    @Query("SELECT t FROM Table t " +
           "WHERE t.restaurant.id = :restaurantId " +
           "AND t.capacity >= :minCapacity " +
           "AND t.status = 'AVAILABLE' " +
           "ORDER BY t.capacity ASC")
    List<Table> findAvailableTablesByCapacity(
        @Param("restaurantId") Long restaurantId,
        @Param("minCapacity") int minCapacity
    );
    
    // Find available tables for time slot (no reservation conflicts)
    @Query("SELECT t FROM Table t " +
           "WHERE t.restaurant.id = :restaurantId " +
           "AND t.capacity >= :partySize " +
           "AND t.status = 'AVAILABLE' " +
           "AND t.id NOT IN (" +
           "    SELECT r.table.id FROM Reservation r " +
           "    WHERE r.reservationTime < :endTime " +
           "    AND FUNCTION('TIMESTAMPADD', HOUR, 2, r.reservationTime) > :startTime " +
           "    AND r.status IN ('PENDING', 'CONFIRMED')" +
           ") " +
           "ORDER BY t.capacity ASC")
    List<Table> findAvailableTablesForTimeSlot(
        @Param("restaurantId") Long restaurantId,
        @Param("partySize") int partySize,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    // Count total tables in restaurant
    long countByRestaurantId(Long restaurantId);
    
    // Count tables by restaurant ID and status
    long countByRestaurantIdAndStatus(Long restaurantId, TableStatus status);
}
