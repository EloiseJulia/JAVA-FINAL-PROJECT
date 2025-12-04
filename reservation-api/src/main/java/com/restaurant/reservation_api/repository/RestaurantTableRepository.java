package com.restaurant.reservation_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.model.RestaurantTable;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
    
    @Query("SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId " +
           "AND t.capacity >= :minCapacity ORDER BY t.capacity ASC")
    List<RestaurantTable> findByRestaurantAndCapacity(
            @Param("restaurantId") Long restaurantId,
            @Param("minCapacity") Integer minCapacity);
    
    Optional<RestaurantTable> findByTableNumber(String tableNumber);
    
    @Query("SELECT t FROM RestaurantTable t LEFT JOIN FETCH t.reservations WHERE t.id = :id")
    Optional<RestaurantTable> findByIdWithReservations(@Param("id") Long id);
}