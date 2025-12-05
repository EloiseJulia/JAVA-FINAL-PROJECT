package com.alex.restaurant.repository;

import com.alex.restaurant.entity.Table;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TableRepository extends JpaRepository<Table, Long> {
   
}