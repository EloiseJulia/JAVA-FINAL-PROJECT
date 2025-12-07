package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
}
