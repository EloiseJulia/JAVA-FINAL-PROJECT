package com.restaurant.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurant.model.RestaurantTable;

public interface RestaurantRepository extends JpaRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByCapacityGreaterThanEqual(int minCapacity);

    Optional<RestaurantTable> findByTableNumber(int tableNumber);

}