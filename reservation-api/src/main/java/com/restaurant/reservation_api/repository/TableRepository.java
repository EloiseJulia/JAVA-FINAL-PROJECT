package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TableRepository extends JpaRepository<Table, Long> {
    List<Table> findByRestaurantId(Long restaurantId);

    Optional<Table> findByRestaurantIdAndTableNumber(Long restaurantId, Integer tableNumber);

    @Query("SELECT t FROM Table t WHERE t.restaurant.id = :restaurantId AND t.capacity >= :minCapacity")
    List<Table> findAvailableTablesByRestaurantAndCapacity(
            @Param("restaurantId") Long restaurantId,
            @Param("minCapacity") Integer minCapacity);
}
