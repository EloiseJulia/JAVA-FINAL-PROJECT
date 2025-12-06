package com.restaurant.repository;

import com.restaurant.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for RestaurantTable entity.
 * Provides CRUD operations and custom query methods for table management.
 */
@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    /**
     * Find all tables belonging to a specific restaurant.
     */
    List<RestaurantTable> findByRestaurantId(Long restaurantId);

    /**
     * Find tables with capacity greater than or equal to the specified value.
     */
    List<RestaurantTable> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, Integer capacity);

    /**
     * Find a specific table by restaurant ID and table number.
     */
    Optional<RestaurantTable> findByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);

    /**
     * Check if a table number already exists in a restaurant.
     */
    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);

    /**
     * Find tables ordered by capacity ascending.
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId ORDER BY t.capacity ASC")
    List<RestaurantTable> findByRestaurantIdOrderByCapacityAsc(@Param("restaurantId") Long restaurantId);
}
