package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    List<RestaurantTable> findByRestaurantId(Long restaurantId);

    Optional<RestaurantTable> findByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);

    List<RestaurantTable> findByRestaurantIdAndCapacityBetween(Long restaurantId, Integer minCapacity,
            Integer maxCapacity);

    List<RestaurantTable> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, Integer minCapacity);

    List<RestaurantTable> findByRestaurantIdAndCapacity(Long restaurantId, Integer capacity);

    long countByRestaurantId(Long restaurantId);
}