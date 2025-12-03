package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
}
