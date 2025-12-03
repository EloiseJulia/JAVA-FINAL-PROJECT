package com.restaurant.reservation_api.repository;
import com.restaurant.reservation_api.model.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    
    List<RestaurantTable> findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(Long restaurantId, Integer capacity);
}