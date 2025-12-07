package com.resturant.reservation_api.repository;

import com.resturant.reservation_api.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    // Find restaurant by name
    Optional<Restaurant> findByName(String name);
    
    // Find restaurants by address (containing)
    List<Restaurant> findByAddressContaining(String address);
    
    // Find restaurant by phone number
    Optional<Restaurant> findByPhone(String phone);
    
    // Check if restaurant name already exists
    boolean existsByName(String name);
    
    // Find restaurants with capacity greater than or equal to specified value
    List<Restaurant> findByCapacityGreaterThanEqual(int capacity);
    
    // Find all restaurants with available tables
    @Query("SELECT DISTINCT r FROM Restaurant r " +
           "JOIN r.tables t " +
           "WHERE t.status = 'AVAILABLE'")
    List<Restaurant> findRestaurantsWithAvailableTables();
    
    // Find restaurants by minimum table capacity (tables with sufficient size)
    @Query("SELECT DISTINCT r FROM Restaurant r " +
           "JOIN r.tables t " +
           "WHERE t.capacity >= :minCapacity " +
           "AND t.status = 'AVAILABLE'")
    List<Restaurant> findRestaurantsByMinTableCapacity(@Param("minCapacity") int minCapacity);
}
