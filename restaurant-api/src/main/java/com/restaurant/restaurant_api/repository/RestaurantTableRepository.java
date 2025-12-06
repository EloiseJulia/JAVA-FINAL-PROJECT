package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.entity.Restaurant;
import com.restaurant.restaurant_api.model.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByRestaurantId(Long restaurantId);

    List<RestaurantTable> findBySeatsGreaterThanEqual(int seats);

    List<RestaurantTable> findByRestaurant(Restaurant restaurant);

}
