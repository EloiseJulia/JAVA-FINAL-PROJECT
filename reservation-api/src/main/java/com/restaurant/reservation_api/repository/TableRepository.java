package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TableRepository extends JpaRepository<TableEntity, Long> {
    List<TableEntity> findByRestaurantId(Long restaurantId);
}
