package com.restaurant.reservation_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurant.reservation_api.entity.DiningTable;

public interface DiningTableRepository extends JpaRepository<DiningTable, Integer> {

}
