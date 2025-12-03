// src/main/java/com/restaurant/reservation_api/repository/TableRepository.java
package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for Table entities.
 */
public interface TableRepository extends JpaRepository<TableEntity, Long> {
}