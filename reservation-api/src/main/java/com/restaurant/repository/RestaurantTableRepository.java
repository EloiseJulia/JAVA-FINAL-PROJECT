package com.restaurant.repository;

import java.util.List;  // 更新import
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restaurant.model.entity.RestaurantTable;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {  // 更新泛型
    List<RestaurantTable> findByRestaurantId(Long restaurantId);  // 更新返回类型
    Optional<RestaurantTable> findByRestaurantIdAndTableNumber(Long restaurantId, Integer tableNumber);
}