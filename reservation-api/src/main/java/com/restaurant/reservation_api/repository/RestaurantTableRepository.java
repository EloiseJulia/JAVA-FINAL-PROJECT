package com.restaurant.reservation_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurant.reservation_api.model.RestaurantTable;

import java.util.List;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
}
