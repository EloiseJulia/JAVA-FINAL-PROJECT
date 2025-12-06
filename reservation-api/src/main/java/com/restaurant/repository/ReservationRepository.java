package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.TableEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
            SELECT r FROM Reservation r
            WHERE r.table = :table
              AND r.status <> 'CANCELLED'
              AND (r.startTime < :endTime AND r.endTime > :startTime)
            """)
    List<Reservation> findConflicts(@Param("table") TableEntity table,
                                    @Param("startTime") LocalDateTime startTime,
                                    @Param("endTime") LocalDateTime endTime);

    List<Reservation> findByCustomerIdOrderByStartTimeDesc(Long customerId);

    @Query(value = """
        SELECT 
            rest.name as restaurantName, 
            FORMATDATETIME(r.start_time, 'yyyy-MM') as month, 
            COUNT(r.id) as count
        FROM reservations r
        JOIN restaurant_tables t ON r.table_id = t.id
        JOIN restaurants rest ON t.restaurant_id = rest.id
        GROUP BY rest.name, FORMATDATETIME(r.start_time, 'yyyy-MM')
        ORDER BY rest.name, month
    """, nativeQuery = true)
    List<Object[]> getMonthlyReportRaw();
}
