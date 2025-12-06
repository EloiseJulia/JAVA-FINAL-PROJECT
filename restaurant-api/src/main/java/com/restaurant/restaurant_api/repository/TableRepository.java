package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TableRepository extends JpaRepository<DiningTable, Long> {

    // 查某餐厅的所有桌子
    List<DiningTable> findByRestaurantId(Long restaurantId);

    // 查某餐厅下是否存在相同桌号（防止重复桌号）
    Optional<DiningTable> findByRestaurantIdAndTableNumber(Long restaurantId, Integer tableNumber);

    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, Integer tableNumber);
}
