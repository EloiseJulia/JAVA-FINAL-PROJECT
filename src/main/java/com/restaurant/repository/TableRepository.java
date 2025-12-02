package com.restaurant.repository;

import com.restaurant.model.entity.Restaurant;
import com.restaurant.model.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TableRepository extends JpaRepository<RestaurantTable, Long> {

    /**
     * 根据餐厅ID查找所有餐桌
     */
    List<RestaurantTable> findByRestaurantId(Long restaurantId);

    /**
     * 根据餐厅和桌号查找餐桌
     */
    Optional<RestaurantTable> findByRestaurantAndTableNumber(Restaurant restaurant, String tableNumber);

    /**
     * 检查餐厅中桌号是否已存在
     */
    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);

    /**
     * 根据餐厅ID和容量查找可用餐桌
     */
    List<RestaurantTable> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, Integer minCapacity);

    /**
     * 查找能容纳指定人数的最小餐桌
     */
    @Query("SELECT t FROM Table t WHERE t.restaurant.id = :restaurantId AND t.capacity >= :numberOfGuests ORDER BY t.capacity ASC")
    List<RestaurantTable> findSmallestAvailableTable(@Param("restaurantId") Long restaurantId,
            @Param("numberOfGuests") Integer numberOfGuests);

    /**
     * 获取餐厅的所有餐桌及其预订信息
     */
    @Query("SELECT DISTINCT t FROM Table t LEFT JOIN FETCH t.reservations WHERE t.restaurant.id = :restaurantId")
    List<RestaurantTable> findByRestaurantIdWithReservations(@Param("restaurantId") Long restaurantId);
}
