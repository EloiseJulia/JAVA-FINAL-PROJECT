package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TableEntityRepository extends JpaRepository<TableEntity, Long> {
    // ✅ 显式声明方法，消除编译错误
    List<TableEntity> findByRestaurantId(Long restaurantId);
}