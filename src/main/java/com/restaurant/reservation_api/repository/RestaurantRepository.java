package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    Optional<Restaurant> findByName(String name);
    
    List<Restaurant> findByCity(String city);
    
    @Query("SELECT r FROM Restaurant r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(r.city) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Restaurant> searchByNameOrCity(@Param("keyword") String keyword);
    
    boolean existsByNameAndCity(String name, String city);
}