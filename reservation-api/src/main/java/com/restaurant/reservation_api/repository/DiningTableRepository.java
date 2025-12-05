package com.restaurant.reservation_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.model.DiningTable;

@Repository
public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {

        List<DiningTable> findByRestaurantId(Long restaurantId);

        Optional<DiningTable> findByRestaurantIdAndId(Long restaurantId, Long id);
}
