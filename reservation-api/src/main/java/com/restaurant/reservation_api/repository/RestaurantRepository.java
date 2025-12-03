// src/main/java/com/restaurant/reservation_api/repository/RestaurantRepository.java
package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for Restaurant entities.
 */
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
}