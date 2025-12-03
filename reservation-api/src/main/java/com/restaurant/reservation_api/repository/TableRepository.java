package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TableRepository extends JpaRepository<RestaurantTable, Long> {

    // 1. 查找某家餐厅的所有桌子
    List<RestaurantTable> findByRestaurantId(Long restaurantId);

    // 2. 查找某家餐厅中，容量大于或等于指定人数的桌子
    // 比如：客人有3位，必须找容量 >= 3 的桌子
    List<RestaurantTable> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, Integer capacity);
}