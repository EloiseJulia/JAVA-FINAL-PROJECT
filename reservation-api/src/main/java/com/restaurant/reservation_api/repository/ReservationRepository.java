package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByTableAndReservationTimeBetween(DiningTable table, LocalDateTime start, LocalDateTime end);

    List<Reservation> findByCustomerOrderByReservationTimeDesc(Customer customer);

    List<Reservation> findByTableAndReservationTimeAndStatusIn(DiningTable table, LocalDateTime time,
            List<ReservationStatus> statuses);

    List<Reservation> findByTableAndStatusIn(DiningTable table, List<ReservationStatus> statuses);
}
