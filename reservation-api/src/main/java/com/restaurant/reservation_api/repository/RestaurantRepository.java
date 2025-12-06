package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    @Query("SELECT DISTINCT r FROM Restaurant r LEFT JOIN FETCH r.tables")
    List<Restaurant> findAllWithTables();

    @Query("SELECT DISTINCT r FROM Restaurant r LEFT JOIN FETCH r.tables WHERE r.id = :id")
    Optional<Restaurant> findByIdWithTables(@Param("id") Long id);
}