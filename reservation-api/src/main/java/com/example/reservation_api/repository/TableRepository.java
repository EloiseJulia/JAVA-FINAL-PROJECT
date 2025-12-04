package com.example.reservation_api.repository;

import com.example.reservation_api.model.Table;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TableRepository extends JpaRepository<Table, Long> {
    List<Table> findAllByRestaurantId(Long restaurantId);
}