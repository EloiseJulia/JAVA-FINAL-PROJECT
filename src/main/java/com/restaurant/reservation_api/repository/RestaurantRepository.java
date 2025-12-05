package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Integer> {
    
    Optional<Restaurant> findByRestaurantName(String restaurantName);
    
    List<Restaurant> findByRestaurantAddressContaining(String address);
    
    @Query("SELECT r FROM Restaurant r WHERE LOWER(r.restaurantName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(r.restaurantAddress) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Restaurant> searchByNameOrAddress(@Param("keyword") String keyword);
    
    boolean existsByRestaurantNameAndRestaurantAddress(String restaurantName, String restaurantAddress);
}