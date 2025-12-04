package com.restaurant.repository;

import com.restaurant.model.ReservationStatus;
import com.restaurant.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Repository for RestaurantTable entity.
 * Provides CRUD operations and custom queries for table availability.
 */
@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    /**
     * Find all tables belonging to a specific restaurant.
     */
    List<RestaurantTable> findByRestaurantId(Long restaurantId);

    /**
     * Find a specific table by restaurant ID and table number.
     */
    Optional<RestaurantTable> findByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);

    /**
     * Check if a table number already exists in a restaurant.
     */
    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);

    /**
     * Find tables with minimum capacity in a restaurant.
     */
    List<RestaurantTable> findByRestaurantIdAndCapacityGreaterThanEqual(
            Long restaurantId, Integer minCapacity);

    /**
     * Find available tables for a specific restaurant, date, and time with specified statuses to exclude.
     * A table is available if it has no reservations with the given statuses at the given time.
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId " +
           "AND t.capacity >= :partySize " +
           "AND t.id NOT IN (" +
           "  SELECT r.table.id FROM Reservation r " +
           "  WHERE r.table.restaurant.id = :restaurantId " +
           "  AND r.reservationDate = :date " +
           "  AND r.reservationTime = :time " +
           "  AND r.status IN :statuses" +
           ")")
    List<RestaurantTable> findAvailableTables(
            @Param("restaurantId") Long restaurantId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time,
            @Param("partySize") Integer partySize,
            @Param("statuses") List<ReservationStatus> statuses);

    /**
     * Find available tables excluding active reservations (PENDING or CONFIRMED).
     * Convenience method using default active statuses.
     */
    default List<RestaurantTable> findAvailableTablesExcludingActive(
            Long restaurantId, LocalDate date, LocalTime time, Integer partySize) {
        return findAvailableTables(restaurantId, date, time, partySize,
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));
    }

    /**
     * Count tables in a restaurant.
     */
    long countByRestaurantId(Long restaurantId);
}

