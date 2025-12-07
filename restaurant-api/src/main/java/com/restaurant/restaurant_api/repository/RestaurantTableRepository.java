package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.entity.Restaurant;
import com.restaurant.restaurant_api.model.enums.*;
import com.restaurant.restaurant_api.model.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    List<RestaurantTable> findByRestaurantId(Long restaurantId);

    List<RestaurantTable> findByCapacityGreaterThanEqual(int capacity);

    List<RestaurantTable> findByRestaurant(Restaurant restaurant);

    Optional<RestaurantTable> findByTableNumberAndRestaurantId(Integer tableNumber, Long restaurantId);

    List<RestaurantTable> findByRestaurantIdAndStatus(Long restaurantId, TableStatus status);
}