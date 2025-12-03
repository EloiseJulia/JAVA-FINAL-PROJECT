package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.ReservationTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TableRepository extends JpaRepository<ReservationTable, Long> {
    List<ReservationTable> findByRestaurantId(Long restaurantId);
}