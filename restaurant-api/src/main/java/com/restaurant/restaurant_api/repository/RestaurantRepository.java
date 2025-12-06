package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    Optional<Restaurant> findByName(String name);

    boolean existsByName(String name);
}

