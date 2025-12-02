package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    
    List<RestaurantTable> findByRestaurant(Restaurant restaurant);
    
    Optional<RestaurantTable> findByIdAndRestaurant(Long id, Restaurant restaurant);
    
    List<RestaurantTable> findByRestaurantAndCapacityGreaterThanEqual(
        Restaurant restaurant, Integer capacity);
}