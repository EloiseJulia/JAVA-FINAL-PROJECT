package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByTableIdAndDateAndStatusIn(Long tableId, LocalDate date, List<ReservationStatus> statuses);

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByTable_Restaurant_IdAndDateAndStatusIn(Long restaurantId, LocalDate date,
            List<ReservationStatus> statuses);
}