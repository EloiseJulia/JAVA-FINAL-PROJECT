package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TableRepository extends JpaRepository<Table, Long> {
    // 允许通过餐厅ID查找所有桌位，用于可用性检查
    List<Table> findByRestaurantId(Long restaurantId);
}