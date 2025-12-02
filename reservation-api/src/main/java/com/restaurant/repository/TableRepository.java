package com.restaurant.repository;

import com.restaurant.model.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for TableEntity
 */
@Repository
public interface TableRepository extends JpaRepository<TableEntity, Long> {

    // Find all tables belonging to a restaurant
    List<TableEntity> findByRestaurantId(Long restaurantId);

    // Find tables with capacity greater than or equal to a specific number
    List<TableEntity> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, int capacity);
}
