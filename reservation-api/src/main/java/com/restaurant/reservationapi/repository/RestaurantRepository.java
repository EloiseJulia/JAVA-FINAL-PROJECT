// repository/RestaurantRepository.java
package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
}