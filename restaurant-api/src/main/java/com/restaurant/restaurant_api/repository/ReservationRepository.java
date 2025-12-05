package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByRestaurantId(Long restaurantId);

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByCustomerIdAndRestaurantId(Long customerId, Long restaurantId);
}
