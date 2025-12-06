package com.restaurant.repository;

import com.restaurant.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Restaurant entity.
 * Provides CRUD operations and custom query methods.
 */
@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    /**
     * Find restaurants by name containing the given string (case-insensitive).
     */
    List<Restaurant> findByNameContainingIgnoreCase(String name);

    /**
     * Find restaurants by address containing the given string (case-insensitive).
     */
    List<Restaurant> findByAddressContainingIgnoreCase(String address);

    /**
     * Check if a restaurant exists with the given name.
     */
    boolean existsByNameIgnoreCase(String name);
}
