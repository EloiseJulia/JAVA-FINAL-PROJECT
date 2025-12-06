package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TableRepository extends JpaRepository<Table, Long> {
    List<Table> findByRestaurantId(Long restaurantId);
}