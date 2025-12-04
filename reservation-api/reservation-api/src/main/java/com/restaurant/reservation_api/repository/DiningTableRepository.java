package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {

    List<DiningTable> findByRestaurantId(Long restaurantId);

    Optional<DiningTable> findByIdAndRestaurantId(Long id, Long restaurantId);
}
