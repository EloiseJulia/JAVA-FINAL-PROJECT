package com.restaurant.repository;

import com.restaurant.model.entity.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {
    List<DiningTable> findByRestaurantId(Long restaurantId);

    List<DiningTable> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, Integer capacity);
}