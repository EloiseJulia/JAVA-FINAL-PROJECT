package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {
    List<DiningTable> findByRestaurant(Restaurant restaurant);

    List<DiningTable> findByRestaurantId(Long restaurantId);
}
