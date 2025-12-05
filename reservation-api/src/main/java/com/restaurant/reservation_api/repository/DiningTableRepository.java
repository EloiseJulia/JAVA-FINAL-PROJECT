package com.restaurant.reservation_api.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.model.DiningTable;

@Repository
public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {

    List<DiningTable> findByRestaurantId(Long restaurantId);

    Optional<DiningTable> findByRestaurantIdAndId(Long restaurantId, Long id);

    @Query("select t from DiningTable t " +
            "where t.restaurant.id = :restaurantId " +
            "and t.id not in :occupied")
    List<DiningTable> findAvailableTables(@Param("restaurantId") Long restaurantId,
            @Param("occupied") Collection<Long> occupied);
}
