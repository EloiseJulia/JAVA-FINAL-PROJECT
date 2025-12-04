package com.restaurant.repo;

import com.restaurant.entity.Restaurant;
import com.restaurant.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TableRepo extends JpaRepository<RestaurantTable, Long> {
    // Find tables by restaurant
    List<RestaurantTable> findByRestaurant(Restaurant restaurant);

    // Find table by restaurant and table number
    Optional<RestaurantTable> findByRestaurantAndTableNumber(Restaurant restaurant, String tableNumber);
}