// src/main/java/com/restaurant/repository/TableRepository.java
package com.restaurant.repository;

import com.restaurant.entity.Table;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TableRepository extends JpaRepository<Table, Long> {
    List<Table> findByRestaurantId(Long restaurantId);
}