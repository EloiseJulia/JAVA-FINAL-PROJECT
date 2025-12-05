package com.example.reservation_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.reservation_api.model.Table;

public interface TableRepository extends JpaRepository<Table, Long> {
    List<Table> findAllByRestaurantId(Long restaurantId);
}