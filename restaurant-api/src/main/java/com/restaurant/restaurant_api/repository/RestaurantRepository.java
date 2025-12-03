package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.Restaurant;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    @EntityGraph(attributePaths = "tables")
    Optional<Restaurant> findWithTablesById(Long id);
}
