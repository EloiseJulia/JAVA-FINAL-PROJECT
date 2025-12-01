package com.restaurant.repository;

import com.restaurant.entity.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {

    List<DiningTable> findByRestaurantId(Long restaurantId);

    List<DiningTable> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, int capacity);
}


