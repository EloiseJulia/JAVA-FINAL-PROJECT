package com.restaurant.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurant.model.Reservation;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByReservationDate(LocalDate date);

    List<Reservation> findByRestaurantTableId(Long restaurantTableId);

    List<Reservation> findByRestaurantTableIdAndReservationDate(Long restaurantTableId, LocalDate date);
}