package com.alex.restaurant.repository;

import com.alex.restaurant.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;  // FIXED: Import for findAll/findById

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {  // FIXED: Extends provides findAll/findById
    // No custom queries needed yet
}