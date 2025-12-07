package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.entity.Customer;
import com.restaurant.restaurant_api.model.entity.Reservation;
import com.restaurant.restaurant_api.model.entity.Restaurant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByRestaurantId(Long restaurantId);

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByCustomerIdAndRestaurantId(Long customerId, Long restaurantId);

    List<Reservation> findByRestaurantAndStartTime(Restaurant restaurant, LocalDateTime startTime);

    List<Reservation> findByRestaurant(Restaurant restaurant);

    List<Reservation> findByCustomer(Customer customer);

}
