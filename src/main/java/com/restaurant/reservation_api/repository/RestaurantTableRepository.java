package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    
    List<RestaurantTable> findByRestaurant(Restaurant restaurant);
    
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
    
    Optional<RestaurantTable> findByRestaurantAndTableNumber(Restaurant restaurant, Integer tableNumber);
    
    @Query("SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId AND t.capacity >= :minCapacity")
    List<RestaurantTable> findByRestaurantIdAndCapacityGreaterThanEqual(@Param("restaurantId") Long restaurantId, 
                                                                        @Param("minCapacity") Integer minCapacity);
    
    @Query("SELECT COUNT(t) FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId")
    long countByRestaurantId(@Param("restaurantId") Long restaurantId);
}