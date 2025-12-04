package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TableRepository extends JpaRepository<TableEntity, Long> {
}