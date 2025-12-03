package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findByReservationNumber(String reservationNumber);

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByRestaurantId(Long restaurantId);

    List<Reservation> findByCustomerIdAndStatus(Long customerId, Reservation.Status status);

    List<Reservation> findByRestaurantIdAndStatus(Long restaurantId, Reservation.Status status);

    List<Reservation> findByStartTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    List<Reservation> findByRestaurantIdAndStartTimeBetween(Long restaurantId, LocalDateTime startTime,
            LocalDateTime endTime);

    List<Reservation> findByCustomerIdAndStartTimeAfter(Long customerId, LocalDateTime startTime);

    List<Reservation> findByRestaurantIdAndStartTimeAfter(Long restaurantId, LocalDateTime startTime);

    long countByCustomerIdAndStatus(Long customerId, Reservation.Status status);
}