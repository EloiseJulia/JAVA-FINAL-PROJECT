package com.restaurant.repository;

import com.restaurant.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
    
    @Query("SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId AND t.capacity >= :minCapacity")
    List<RestaurantTable> findByRestaurantIdAndCapacityGreaterThanEqual(
            @Param("restaurantId") Long restaurantId, 
            @Param("minCapacity") Integer minCapacity);
    
    Optional<RestaurantTable> findByRestaurantIdAndTableNumber(Long restaurantId, Integer tableNumber);
    
    @Query("SELECT t FROM RestaurantTable t LEFT JOIN FETCH t.reservations WHERE t.id = :id")
    Optional<RestaurantTable> findByIdWithReservations(@Param("id") Long id);
    
    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, Integer tableNumber);
}
