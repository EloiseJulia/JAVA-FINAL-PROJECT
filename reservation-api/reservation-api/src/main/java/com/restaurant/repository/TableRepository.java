package com.restaurant.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurant.model.RestaurantTable;

public interface TableRepository extends JpaRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByRestaurantId(Long restaurantId);

    List<RestaurantTable> findByCapacityGreaterThanEqual(int minCapacity);

    Optional<RestaurantTable> findByTableNumber(int tableNumber);

    Optional<RestaurantTable> findByRestaurantIdAndTableNumber(Long restaurantId, int tableNumber);
}
