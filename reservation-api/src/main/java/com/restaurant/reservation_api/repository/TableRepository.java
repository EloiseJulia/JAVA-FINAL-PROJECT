package com.restaurant.reservation_api.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.model.TableModel;

@Repository
public interface TableRepository extends JpaRepository<TableModel, Long> {
    Optional<TableModel> findByTableNumber(String tableNumber);

    List<TableModel> findByCapacity(Integer capacity);

    // Check restaurant'table capacity >= guestcount
    List<TableModel> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, Integer guestCount);

    // Check restaurant'table CONFIRMED for a specific date
    @Query("SELECT rt.id FROM Reservation r JOIN r.table rt WHERE rt.restaurant.id = :restaurantId AND r.reserveDate = :date")
    List<Long> findBookedTableIdsByRestaurantAndDate(@Param("restaurantId") Long restaurantId,
            @Param("date") LocalDate date);
}
