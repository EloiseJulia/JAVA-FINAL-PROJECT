package com.restaurant.reservation_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.TableType;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    List<RestaurantTable> findByTableType(TableType tableType);
    
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
    
    List<RestaurantTable> findByRestaurantIdAndTableType(Long restaurantId, TableType tableType);
}