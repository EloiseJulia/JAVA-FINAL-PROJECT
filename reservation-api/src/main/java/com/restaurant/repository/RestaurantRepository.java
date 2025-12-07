package com.restaurant.repository;

import com.restaurant.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    @Query("SELECT DISTINCT r FROM Restaurant r LEFT JOIN FETCH r.tables")
    List<Restaurant> findAllWithTables();
    
    @Query("SELECT DISTINCT r FROM Restaurant r LEFT JOIN FETCH r.tables WHERE r.id = :id")
    Optional<Restaurant> findByIdWithTables(Long id);
}

