package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    // 魔法方法：Spring 会自动把名字解析成 SQL: SELECT * FROM tables WHERE restaurant_id = ?
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
}