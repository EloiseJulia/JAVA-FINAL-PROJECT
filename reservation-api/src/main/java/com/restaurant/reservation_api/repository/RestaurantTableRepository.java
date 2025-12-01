package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    // ✨ 以后可能会用到：找出某个餐厅所有的桌子
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
}