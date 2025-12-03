package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    /**
     * 查找某一餐厅的所有桌位。
     * 
     * @param restaurantId 餐厅ID
     * @return 桌位列表
     */
    List<RestaurantTable> findByRestaurantId(Long restaurantId);

    /**
     * 查找某一餐厅中满足最小容量要求的桌位。
     * 
     * @param restaurantId 餐厅ID
     * @param capacity     最小容量
     * @return 满足条件的桌位列表
     */
    List<RestaurantTable> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, int capacity);
}