package com.restaurant.reservation_api.repository;
import com.restaurant.reservation_api.model.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TableRepository extends JpaRepository<TableEntity, Long> {
    List<TableEntity> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, Integer requiredCapacity);
}