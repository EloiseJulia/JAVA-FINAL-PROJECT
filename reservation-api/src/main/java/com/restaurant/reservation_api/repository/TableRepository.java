package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TableRepository extends JpaRepository<TableEntity, Long> {

    List<TableEntity> findByRestaurantId(Long restaurantId);

    List<TableEntity> findByRestaurantIdAndIsAvailableTrue(Long restaurantId);

    List<TableEntity> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, Integer capacity);

    @Query("SELECT t FROM TableEntity t WHERE t.restaurant.id = :restaurantId " +
            "AND t.isAvailable = true " +
            "AND t.capacity >= :partySize " +
            "AND NOT EXISTS (" +
            "  SELECT r FROM Reservation r WHERE r.table = t " +
            "  AND r.reservationTime >= :startTime " +
            "  AND r.reservationTime < :endTime " +
            "  AND r.status NOT IN ('CANCELLED', 'COMPLETED')" +
            ")")
    List<TableEntity> findAvailableTablesForTimeSlot(
            @Param("restaurantId") Long restaurantId,
            @Param("partySize") Integer partySize,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
