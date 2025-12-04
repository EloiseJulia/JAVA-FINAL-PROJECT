package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Collection;
import com.restaurant.model.ReservationStatus;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerIdOrderByDateDesc(Long customerId);

    // find reservations for specific table on a date and time (exact time
    // collisions or overlapping logic)
    @Query("select r from Reservation r where r.table = :table and r.date = :date and r.time = :time and r.status in ('PENDING','CONFIRMED')")
    List<Reservation> findConflictingReservations(RestaurantTable table, LocalDate date, LocalTime time);

    // find reservations for a table on a date filtering by status set
    List<Reservation> findByTableAndDateAndStatusIn(RestaurantTable table, LocalDate date,
            Collection<ReservationStatus> statuses);

    // find by restaurant date/time: get reservations linked to tables of a
    // restaurant
    @Query("select r from Reservation r where r.table.restaurant.id = :restaurantId and r.date = :date and r.time = :time and r.status in ('PENDING','CONFIRMED')")
    List<Reservation> findByRestaurantAndDateTime(Long restaurantId, LocalDate date, LocalTime time);

    // find reservations for all tables of a restaurant on a date (ignoring time)
    List<Reservation> findByTableRestaurantIdAndDate(Long restaurantId, LocalDate date);
}
