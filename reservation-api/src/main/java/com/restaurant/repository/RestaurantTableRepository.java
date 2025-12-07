package com.restaurant.repository;

import com.restaurant.model.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    
    // JPQL query constants
    String QUERY_FIND_AVAILABLE_TABLES_BY_CAPACITY = "SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId AND t.capacity >= :capacity";
    String QUERY_FIND_BY_RESTAURANT_ID_AND_CAPACITY_BETWEEN = "SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId AND t.capacity BETWEEN :minCapacity AND :maxCapacity";
    String QUERY_FIND_LARGEST_TABLE_IN_RESTAURANT = "SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId ORDER BY t.capacity DESC";
    
    /**
     * Find all tables belonging to a specific restaurant
     */
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
    
    /**
     * Find table by restaurant ID and table number
     */
    Optional<RestaurantTable> findByRestaurantIdAndTableNumber(Long restaurantId, Integer tableNumber);
    
    /**
     * Check if table number already exists in a restaurant
     */
    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, Integer tableNumber);
    
    /**
     * Find available tables by capacity (for a specific restaurant)
     * Available means: tables with enough capacity
     */
    @Query(QUERY_FIND_AVAILABLE_TABLES_BY_CAPACITY)
    List<RestaurantTable> findAvailableTablesByCapacity(
            @Param("restaurantId") Long restaurantId,
            @Param("capacity") Integer capacity);
    
    /**
     * Find tables with exact capacity
     */
    List<RestaurantTable> findByRestaurantIdAndCapacity(Long restaurantId, Integer capacity);
    
    /**
     * Find tables with capacity between min and max
     */
    @Query(QUERY_FIND_BY_RESTAURANT_ID_AND_CAPACITY_BETWEEN)
    List<RestaurantTable> findByRestaurantIdAndCapacityBetween(
            @Param("restaurantId") Long restaurantId,
            @Param("minCapacity") Integer minCapacity,
            @Param("maxCapacity") Integer maxCapacity);
    
    /**
     * Count tables in a restaurant
     */
    long countByRestaurantId(Long restaurantId);
    
    /**
     * Find the largest table in a restaurant
     */
    @Query(QUERY_FIND_LARGEST_TABLE_IN_RESTAURANT)
    List<RestaurantTable> findLargestTableInRestaurant(@Param("restaurantId") Long restaurantId);
    
    /**
     * Delete all tables from a restaurant
     */
    void deleteByRestaurantId(Long restaurantId);
}