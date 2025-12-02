package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Restaurant entity.
 */
@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    // Find reservations for a specific table and time range
    List<Reservation> findByTableIdAndReservationTimeBetween(Long tableId, LocalDateTime start, LocalDateTime end);

    // Find restaurants with names containing the keyword (case-insensitive)
    List<Restaurant> findByNameContainingIgnoreCase(String name);

    // Find restaurants with addresses containing the keyword (case-insensitive)
    List<Restaurant> findByAddressContainingIgnoreCase(String address);
}
