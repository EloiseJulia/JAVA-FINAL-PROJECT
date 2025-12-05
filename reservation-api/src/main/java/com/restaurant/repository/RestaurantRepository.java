package com.restaurant.repository;

import com.restaurant.model.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    /**
     * Find restaurant by name (case-insensitive)
     */
    Optional<Restaurant> findByNameIgnoreCase(String name);
    
    /**
     * Check if restaurant exists with given name (case-insensitive)
     */
    boolean existsByNameIgnoreCase(String name);
    
    /**
     * Find restaurants by address containing keyword
     */
    @Query("SELECT r FROM Restaurant r WHERE LOWER(r.address) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    java.util.List<Restaurant> findByAddressContaining(@Param("keyword") String keyword);
    
    /**
     * Find restaurants open at a specific time
     */
    @Query("SELECT r FROM Restaurant r WHERE r.openingTime <= :time AND r.closingTime >= :time")
    java.util.List<Restaurant> findOpenAtTime(@Param("time") java.time.LocalTime time);
    
    /**
     * Find restaurants with minimum table capacity
     */
    @Query("SELECT DISTINCT r FROM Restaurant r JOIN r.tables t WHERE t.capacity >= :minCapacity")
    java.util.List<Restaurant> findWithTableCapacityAtLeast(@Param("minCapacity") Integer minCapacity);
}