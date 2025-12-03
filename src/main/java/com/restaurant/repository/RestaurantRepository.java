package com.restaurant.repository;

import com.restaurant.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    List<Restaurant> findByCity(String city);
    
    @Query("SELECT r FROM Restaurant r LEFT JOIN FETCH r.tables WHERE r.id = :id")
    Optional<Restaurant> findByIdWithTables(@Param("id") Long id);
    
    @Query("SELECT r FROM Restaurant r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Restaurant> findByNameContainingIgnoreCase(@Param("name") String name);
    
    boolean existsByNameAndAddress(String name, String address);
}
