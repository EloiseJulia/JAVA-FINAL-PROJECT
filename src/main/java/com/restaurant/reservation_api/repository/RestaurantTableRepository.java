package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
    
    @Query("SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId " +
           "AND t.capacity >= :numberOfGuests " +
           "AND NOT EXISTS (" +
           "  SELECT r FROM Reservation r WHERE r.table = t " +
           "  AND r.status IN (com.restaurant.reservation_api.entity.ReservationStatus.PENDING, " +
           "                   com.restaurant.reservation_api.entity.ReservationStatus.CONFIRMED) " +
           "  AND r.reservationDateTime = :reservationDateTime" +
           ")")
    List<RestaurantTable> findAvailableTables(@Param("restaurantId") Long restaurantId,
                                              @Param("numberOfGuests") Integer numberOfGuests,
                                              @Param("reservationDateTime") LocalDateTime reservationDateTime);
}

