package com.restaurant.reservation_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.model.Restaurant;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    Optional<Restaurant> findByName(String name);
    
    @Query("SELECT r FROM Restaurant r LEFT JOIN FETCH r.tables WHERE r.id = :id")
    Optional<Restaurant> findByIdWithTables(@Param("id") Long id);
}