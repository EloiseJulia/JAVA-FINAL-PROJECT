package com.restaurant.repository;

import com.restaurant.model.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByCity(String city);

    List<Restaurant> findByNameContainingIgnoreCase(String name);

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);
}