package com.restaurant.repository;

import com.restaurant.model.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;

public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {

    // 查询某餐厅某天某个slot空闲的桌子
    @Query("""
            SELECT t FROM DiningTable t
            WHERE t.restaurant.id = :restaurantId
            AND t.id NOT IN (
                SELECT r.table.id FROM Reservation r
                WHERE r.reservationDate = :date
                AND r.timeSlot = :slot
                AND r.status IN ('PENDING', 'CONFIRMED')
            )
            """)
    List<DiningTable> findAvailableTables(Long restaurantId, LocalDate date, int slot);
}