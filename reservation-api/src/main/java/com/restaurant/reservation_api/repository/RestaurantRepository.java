package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Restaurant entity
 * Provides CRUD operations and custom query methods for restaurants
 */
@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    /**
     * Find a restaurant by its name
     * 
     * @param name the restaurant name
     * @return the restaurant if found, null otherwise
     */
    Restaurant findByName(String name);
}
