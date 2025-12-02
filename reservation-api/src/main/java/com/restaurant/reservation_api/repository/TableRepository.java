package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository interface for Table entity
 * Provides CRUD operations and custom query methods for dining tables
 */
@Repository
public interface TableRepository extends JpaRepository<Table, Long> {
    /**
     * Find all tables for a specific restaurant
     * 
     * @param restaurantId the restaurant ID
     * @return list of tables in the restaurant
     */
    List<Table> findByRestaurantId(Long restaurantId);

    /**
     * Find a table by restaurant ID and table number
     * 
     * @param restaurantId the restaurant ID
     * @param tableNumber  the table number
     * @return the table if found, null otherwise
     */
    Table findByRestaurantIdAndTableNumber(Long restaurantId, Integer tableNumber);

    /**
     * Find all tables with capacity greater than or equal to the given number of
     * guests
     * 
     * @param restaurantId   the restaurant ID
     * @param numberOfGuests the number of guests
     * @return list of tables that can accommodate the guests
     */
    @Query("SELECT t FROM Table t WHERE t.restaurant.id = :restaurantId AND t.capacity >= :numberOfGuests")
    List<Table> findAvailableTablesByCapacity(@Param("restaurantId") Long restaurantId,
            @Param("numberOfGuests") Integer numberOfGuests);
}
