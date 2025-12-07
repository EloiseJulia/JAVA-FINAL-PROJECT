package com.restaurant.repository;

import com.restaurant.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for Restaurant entity.
 */
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    boolean existsByNameAndAddress(String name, String address);

    // Find restaurants with names containing the keyword (case-insensitive)
    List<Restaurant> findByNameContainingIgnoreCase(String name);

    // Find restaurants with addresses containing the keyword (case-insensitive)
    List<Restaurant> findByAddressContainingIgnoreCase(String address);
}
