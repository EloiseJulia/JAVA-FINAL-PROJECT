package com.restaurant.repository;

import com.restaurant.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Restaurant entity.
 * Provides CRUD operations and custom queries for restaurant data access.
 */
@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    /**
     * Find restaurant by name (exact match).
     */
    Optional<Restaurant> findByName(String name);

    /**
     * Find restaurants by name containing keyword (case-insensitive).
     */
    List<Restaurant> findByNameContainingIgnoreCase(String keyword);

    /**
     * Find restaurants by address containing keyword (case-insensitive).
     */
    List<Restaurant> findByAddressContainingIgnoreCase(String keyword);

    /**
     * Check if a restaurant with the given name already exists.
     */
    boolean existsByName(String name);

    /**
     * Find all restaurants with tables that have capacity >= specified number.
     */
    @Query("SELECT DISTINCT r FROM Restaurant r JOIN r.tables t WHERE t.capacity >= :minCapacity")
    List<Restaurant> findRestaurantsWithTableCapacity(@Param("minCapacity") int minCapacity);

    /**
     * Find all active restaurants (have at least one table).
     */
    @Query("SELECT r FROM Restaurant r WHERE SIZE(r.tables) > 0")
    List<Restaurant> findActiveRestaurants();
}

