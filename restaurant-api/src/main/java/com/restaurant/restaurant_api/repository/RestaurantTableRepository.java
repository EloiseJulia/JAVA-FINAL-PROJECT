package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
}
