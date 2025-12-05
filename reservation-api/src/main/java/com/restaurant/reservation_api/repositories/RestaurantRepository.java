package com.restaurant.reservation_api.repositories;


import com.restaurant.reservation_api.entities.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
}
