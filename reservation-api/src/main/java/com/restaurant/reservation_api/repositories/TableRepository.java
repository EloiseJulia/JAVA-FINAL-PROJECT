package com.restaurant.reservation_api.repositories;

import com.restaurant.reservation_api.entities.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TableRepository extends JpaRepository<Table, Long> {


    List<Table> findByRestaurantId(Long restaurantId);
}