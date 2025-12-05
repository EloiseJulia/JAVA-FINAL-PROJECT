package com.restaurant.repository;

import com.restaurant.model.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {

    Optional<DiningTable> findByTableNumber(String tableNumber);

    List<DiningTable> findByRestaurantId(Long restaurantId);

    List<DiningTable> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, Integer capacity);

    @Query("SELECT t FROM DiningTable t WHERE t.restaurant.id = :restaurantId AND " +
            "t.id NOT IN (SELECT r.table.id FROM Reservation r WHERE " +
            "r.status NOT IN ('CANCELLED') AND " +
            "((r.reservationDateTime <= :endTime AND r.reservationDateTime >= :startTime) OR " +
            "(r.reservationDateTime >= :startTime AND r.reservationDateTime < :endTime)))")
    List<DiningTable> findAvailableTables(@Param("restaurantId") Long restaurantId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT t FROM DiningTable t WHERE t.restaurant.id = :restaurantId AND " +
            "t.capacity >= :minCapacity AND " +
            "t.id NOT IN (SELECT r.table.id FROM Reservation r WHERE " +
            "r.status NOT IN ('CANCELLED') AND " +
            "((r.reservationDateTime <= :endTime AND r.reservationDateTime >= :startTime) OR " +
            "(r.reservationDateTime >= :startTime AND r.reservationDateTime < :endTime)))")
    List<DiningTable> findAvailableTablesByCapacity(@Param("restaurantId") Long restaurantId,
            @Param("minCapacity") Integer minCapacity,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    boolean existsByTableNumberAndRestaurantId(String tableNumber, Long restaurantId);
}
