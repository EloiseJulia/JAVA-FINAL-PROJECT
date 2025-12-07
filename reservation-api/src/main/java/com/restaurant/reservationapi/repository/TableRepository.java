package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TableRepository extends JpaRepository<RestaurantTable, Long> {
}
