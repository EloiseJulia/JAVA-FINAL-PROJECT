package com.restaurant.repository;

import com.restaurant.model.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TableRepository extends JpaRepository<Table, Long> {
    
    List<Table> findByRestaurantId(Long restaurantId);
    
    /**
     * Find available tables for a restaurant at a specific date and time.
     * A table is available if:
     * 1. It belongs to the restaurant
     * 2. It has sufficient capacity (capacity >= numberOfGuests)
     * 
     * Note: Time conflict checking (overlap detection) is handled in Service layer
     * 
     * @param restaurantId Restaurant ID
     * @param capacity Minimum required capacity
     * @return List of tables that meet the capacity requirement
     */
    @Query("SELECT t FROM Table t " +
           "WHERE t.restaurant.id = :restaurantId " +
           "AND t.capacity >= :capacity " +
           "ORDER BY t.capacity ASC")
    List<Table> findAvailableTablesByRestaurantAndCapacity(
            @Param("restaurantId") Long restaurantId,
            @Param("capacity") Integer capacity);
}

