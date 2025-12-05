package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    @Query("SELECT r FROM Restaurant r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Restaurant> findByNameContainingIgnoreCase(@Param("name") String name);
    
    @Query("SELECT r FROM Restaurant r WHERE r.openingTime <= :currentTime AND r.closingTime >= :currentTime")
    List<Restaurant> findCurrentlyOpen(@Param("currentTime") java.time.LocalTime currentTime);
}