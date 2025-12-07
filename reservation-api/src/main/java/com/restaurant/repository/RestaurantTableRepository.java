// repository/RestaurantTableRepository.java
package com.restaurant.repository;

import com.restaurant.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    
    // 根据餐厅ID查找所有桌子
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
    
    // 根据餐厅ID和桌子编号查找
    Optional<RestaurantTable> findByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);
    
    // 根据餐厅ID和容量查找
    List<RestaurantTable> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, int capacity);
    
    // 根据餐厅ID和容量范围查找
    List<RestaurantTable> findByRestaurantIdAndCapacityBetween(Long restaurantId, int minCapacity, int maxCapacity);
    
    // 查找某个餐厅的空闲桌子（可以扩展为考虑预定时间）
    @Query("SELECT t FROM RestaurantTable t " +
           "WHERE t.restaurant.id = :restaurantId " +
           "AND t.id NOT IN (" +
           "    SELECT r.table.id FROM Reservation r " +
           "    WHERE r.reservationTime BETWEEN :startTime AND :endTime " +
           "    AND r.status IN ('PENDING', 'CONFIRMED')" +
           ")")
    List<RestaurantTable> findAvailableTables(
            @Param("restaurantId") Long restaurantId,
            @Param("startTime") java.time.LocalDateTime startTime,
            @Param("endTime") java.time.LocalDateTime endTime);
    
    // 检查桌号是否在某个餐厅中已存在
    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);
    
    // 统计某个餐厅的桌子数量
    long countByRestaurantId(Long restaurantId);
    
    // 查找餐厅的所有桌子并按容量排序
    List<RestaurantTable> findByRestaurantIdOrderByCapacityDesc(Long restaurantId);
}