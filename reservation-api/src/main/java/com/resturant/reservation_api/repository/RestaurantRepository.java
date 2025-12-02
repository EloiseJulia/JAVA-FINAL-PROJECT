package com.resturant.reservation_api.repository;

import com.resturant.reservation_api.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    // 根据餐厅名称查找餐厅
    Optional<Restaurant> findByName(String name);
    
    // 根据地址查找餐厅列表
    List<Restaurant> findByAddressContaining(String address);
    
    // 根据电话号码查找餐厅
    Optional<Restaurant> findByPhone(String phone);
    
    // 检查餐厅名称是否已存在
    boolean existsByName(String name);
    
    // 查找容量大于等于指定值的餐厅
    List<Restaurant> findByCapacityGreaterThanEqual(int capacity);
    
    // 查找所有有可用餐桌的餐厅
    @Query("SELECT DISTINCT r FROM Restaurant r " +
           "JOIN r.tables t " +
           "WHERE t.status = 'AVAILABLE'")
    List<Restaurant> findRestaurantsWithAvailableTables();
    
    // 根据最小容量查找餐厅（有足够大的餐桌）
    @Query("SELECT DISTINCT r FROM Restaurant r " +
           "JOIN r.tables t " +
           "WHERE t.capacity >= :minCapacity " +
           "AND t.status = 'AVAILABLE'")
    List<Restaurant> findRestaurantsByMinTableCapacity(@Param("minCapacity") int minCapacity);
}
