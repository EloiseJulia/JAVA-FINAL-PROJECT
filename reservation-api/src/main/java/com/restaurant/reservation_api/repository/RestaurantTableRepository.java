package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
    
    @Query("SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId AND t.capacity >= :minCapacity")
    List<RestaurantTable> findByRestaurantIdAndCapacityGreaterThanEqual(
            @Param("restaurantId") Long restaurantId,
            @Param("minCapacity") Integer minCapacity);
    
    @Query("SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId AND t.capacity >= :guests")
    List<RestaurantTable> findAvailableTablesByRestaurantIdAndGuests(
            @Param("restaurantId") Long restaurantId,
            @Param("guests") Integer guests);
}