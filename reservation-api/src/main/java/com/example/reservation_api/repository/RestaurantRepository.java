package com.example.reservation_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.reservation_api.model.Restaurant;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
}