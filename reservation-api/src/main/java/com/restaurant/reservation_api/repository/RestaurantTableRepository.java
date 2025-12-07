package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RestaurantTableRepository extends JpaRepository<TableEntity, Long> {

        List<TableEntity> findByRestaurantId(Long restaurantId);

        @Query("SELECT t FROM RestaurantTable t WHERE t.restaurant.id = :restaurantId " +
                        "AND t.capacity >= :partySize AND t.id NOT IN " +
                        "(SELECT r.table.id FROM Reservation r WHERE r.reservationTime BETWEEN :startTime AND :endTime "
                        +
                        "AND r.status = 'CONFIRMED')")
        List<TableEntity> findAvailableTables(@Param("restaurantId") Long restaurantId,
                        @Param("partySize") Integer partySize,
                        @Param("startTime") LocalDateTime startTime,
                        @Param("endTime") LocalDateTime endTime);
}