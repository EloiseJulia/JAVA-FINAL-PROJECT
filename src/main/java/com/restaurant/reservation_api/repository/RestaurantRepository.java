package com.restaurant.reservation_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurant.reservation_api.entity.Restaurant;

public interface RestaurantRepository extends JpaRepository<Restaurant, Integer> {

}
