// repository/RestaurantRepository.java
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
    
    List<Restaurant> findByNameContainingIgnoreCase(String name);
    
    List<Restaurant> findByAddressContainingIgnoreCase(String address);
    
    Optional<Restaurant> findByPhone(String phone);
    
    Optional<Restaurant> findByEmail(String email);
    
    @Query("SELECT DISTINCT r FROM Restaurant r " +
           "JOIN r.tables t " +
           "WHERE t.capacity >= :minCapacity")
    List<Restaurant> findRestaurantsWithMinimumCapacity(@Param("minCapacity") int minCapacity);
    boolean existsByNameIgnoreCase(String name);
}