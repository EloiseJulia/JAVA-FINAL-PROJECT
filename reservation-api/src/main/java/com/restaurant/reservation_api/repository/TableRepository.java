package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TableRepository extends JpaRepository<RestaurantTable, Long> {

    List<RestaurantTable> findByRestaurantId(Long restaurantId);

    Optional<RestaurantTable> findByTableNumber(String tableNumber);

    @Query("SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId " +
            "AND t.capacity >= :capacity ORDER BY t.capacity ASC")
    List<RestaurantTable> findAvailableTablesByRestaurantAndCapacity(
            @Param("restaurantId") Long restaurantId,
            @Param("capacity") Integer capacity);

    @Query("SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId " +
            "ORDER BY t.capacity ASC")
    List<RestaurantTable> findAllTablesByRestaurantIdOrdered(
            @Param("restaurantId") Long restaurantId);

    boolean existsByTableNumber(String tableNumber);
}