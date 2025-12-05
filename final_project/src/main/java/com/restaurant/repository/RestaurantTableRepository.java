package com.restaurant.repository;

import java.util.List;  // 更新：RestaurantTable

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restaurant.model.RestaurantTable;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {  // 更新：RestaurantTable
    List<RestaurantTable> findByRestaurantId(Long restaurantId);  // 更新：RestaurantTable
}