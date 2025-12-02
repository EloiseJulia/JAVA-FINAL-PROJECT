package com.resturant.reservation_api.repository;

import com.resturant.reservation_api.model.Table;
import com.resturant.reservation_api.model.enums.TableStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TableRepository extends JpaRepository<Table, Long> {
    
    // 根据餐厅ID查找所有餐桌
    List<Table> findByRestaurantId(Long restaurantId);
    
    // 根据餐厅ID和状态查找餐桌
    List<Table> findByRestaurantIdAndStatus(Long restaurantId, TableStatus status);
    
    // 根据餐厅ID和餐桌号查找餐桌
    Optional<Table> findByRestaurantIdAndTableNumber(Long restaurantId, int tableNumber);
    
    // 检查餐厅中餐桌号是否已存在
    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, int tableNumber);
    
    // 根据容量查找餐桌
    List<Table> findByCapacityGreaterThanEqualAndStatus(int capacity, TableStatus status);
    
    // 查找餐厅中指定容量范围的可用餐桌
    @Query("SELECT t FROM Table t " +
           "WHERE t.restaurant.id = :restaurantId " +
           "AND t.capacity >= :minCapacity " +
           "AND t.status = 'AVAILABLE' " +
           "ORDER BY t.capacity ASC")
    List<Table> findAvailableTablesByCapacity(
        @Param("restaurantId") Long restaurantId,
        @Param("minCapacity") int minCapacity
    );
    
    // 查找指定时间段可用的餐桌（无预订冲突）
    @Query("SELECT t FROM Table t " +
           "WHERE t.restaurant.id = :restaurantId " +
           "AND t.capacity >= :partySize " +
           "AND t.status = 'AVAILABLE' " +
           "AND t.id NOT IN (" +
           "    SELECT r.table.id FROM Reservation r " +
           "    WHERE r.reservationTime < :endTime " +
           "    AND FUNCTION('TIMESTAMPADD', HOUR, 2, r.reservationTime) > :startTime " +
           "    AND r.status IN ('PENDING', 'CONFIRMED')" +
           ") " +
           "ORDER BY t.capacity ASC")
    List<Table> findAvailableTablesForTimeSlot(
        @Param("restaurantId") Long restaurantId,
        @Param("partySize") int partySize,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    // 统计餐厅的餐桌总数
    long countByRestaurantId(Long restaurantId);
    
    // 统计餐厅指定状态的餐桌数量
    long countByRestaurantIdAndStatus(Long restaurantId, TableStatus status);
}
