package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Restaurant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findAllByCityIgnoreCaseOrderByNameAsc(String city);
}
