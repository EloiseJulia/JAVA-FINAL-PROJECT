package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.entity.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TableRepository extends JpaRepository<Table, Long> {
    List<Table> findByRestaurantId(Long restaurantId);

    @Query("SELECT t FROM Table t WHERE t.restaurant.id = :restaurantId AND t.capacity >= :capacity")
    List<Table> findByRestaurantIdAndCapacityGreaterThanEqual(@Param("restaurantId") Long restaurantId, @Param("capacity") Integer capacity);
}


