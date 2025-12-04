package com.restaurant.reservation_api.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.model.Reservation;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByRestaurantIdAndReservedDateAndStatus(Long restaurantId, LocalDate reservedDate,
            String status);

    List<Reservation> findByTableIdAndReservedDateAndStatus(Long tableId, LocalDate reservedDate, String status);

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByTableId(Long tableId);
}
