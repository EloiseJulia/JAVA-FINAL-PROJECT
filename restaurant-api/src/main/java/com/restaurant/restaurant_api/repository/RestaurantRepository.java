package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByNameContaining(String name);

    List<Restaurant> findByAddressContaining(String address);

    List<Restaurant> findByPhoneContaining(String phone);

    boolean existsByName(String name);
}
