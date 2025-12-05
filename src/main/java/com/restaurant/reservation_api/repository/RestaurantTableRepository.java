package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.DiningTable;
import com.restaurant.reservation_api.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantTableRepository extends JpaRepository<DiningTable, Integer> {
    
    List<DiningTable> findByRestaurant(Restaurant restaurant);
    
    List<DiningTable> findByRestaurantRestaurantId(Integer restaurantId);
    
    Optional<DiningTable> findByRestaurantAndTableNumber(Restaurant restaurant, String tableNumber);
    
    @Query("SELECT t FROM DiningTable t WHERE t.restaurant.restaurantId = :restaurantId AND t.tableCapacity >= :minCapacity")
    List<DiningTable> findByRestaurantIdAndCapacityGreaterThanEqual(@Param("restaurantId") Integer restaurantId, 
                                                                        @Param("minCapacity") Byte minCapacity);
    
    @Query("SELECT COUNT(t) FROM DiningTable t WHERE t.restaurant.restaurantId = :restaurantId")
    long countByRestaurantId(@Param("restaurantId") Integer restaurantId);
}