package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByTableIdAndDateAndStatusNot(Long tableId, LocalDate date, ReservationStatus status);

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByTable_Restaurant_IdAndDateAndStatusNot(Long restaurantId, LocalDate date,
            ReservationStatus status);
}