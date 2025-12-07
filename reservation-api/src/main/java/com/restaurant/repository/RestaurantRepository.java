// repository/RestaurantRepository.java
package com.restaurant.repository;

import com.restaurant.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    // 根据名称查找餐厅（模糊查询）
    List<Restaurant> findByNameContainingIgnoreCase(String name);
    
    // 根据地址查找餐厅
    List<Restaurant> findByAddressContainingIgnoreCase(String address);
    
    // 根据电话号码查找
    Optional<Restaurant> findByPhone(String phone);
    
    // 根据邮箱查找
    Optional<Restaurant> findByEmail(String email);
    
    // 自定义查询：查找有足够容量的餐厅
    @Query("SELECT DISTINCT r FROM Restaurant r " +
           "JOIN r.tables t " +
           "WHERE t.capacity >= :minCapacity")
    List<Restaurant> findRestaurantsWithMinimumCapacity(@Param("minCapacity") int minCapacity);
    
    // 检查餐厅名称是否已存在（不区分大小写）
    boolean existsByNameIgnoreCase(String name);
}