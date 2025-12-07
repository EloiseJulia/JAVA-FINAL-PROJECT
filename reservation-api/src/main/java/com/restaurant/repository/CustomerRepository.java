package com.restaurant.repository;

import com.restaurant.model.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    String QUERY_FIND_BY_NAME_CONTAINING = "SELECT c FROM Customer c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))";
    String QUERY_FIND_CUSTOMERS_WITH_RESERVATIONS = "SELECT DISTINCT c FROM Customer c WHERE EXISTS (SELECT 1 FROM Reservation r WHERE r.customer = c)";
    String QUERY_FIND_CUSTOMERS_WITHOUT_RESERVATIONS = "SELECT c FROM Customer c WHERE NOT EXISTS (SELECT 1 FROM Reservation r WHERE r.customer = c)";
    String QUERY_FIND_TOP_CUSTOMERS_BY_RESERVATION_COUNT = "SELECT c, COUNT(r) as reservationCount FROM Customer c LEFT JOIN Reservation r ON c.id = r.customer.id GROUP BY c.id ORDER BY reservationCount DESC";
    String QUERY_FIND_BY_CREATED_AT_BETWEEN = "SELECT c FROM Customer c WHERE c.createdAt BETWEEN :startDate AND :endDate";
    String QUERY_COUNT_ACTIVE_CUSTOMERS_IN_PERIOD = "SELECT COUNT(DISTINCT c) FROM Customer c JOIN Reservation r ON c.id = r.customer.id WHERE r.reservationDate BETWEEN :startDate AND :endDate";
    String QUERY_DELETE_CUSTOMERS_WITHOUT_RESERVATIONS = "DELETE FROM Customer c WHERE NOT EXISTS (SELECT 1 FROM Reservation r WHERE r.customer = c)";
    String QUERY_FIND_CUSTOMERS_WITH_UPCOMING_RESERVATIONS = "SELECT DISTINCT c FROM Customer c JOIN Reservation r ON c.id = r.customer.id WHERE r.reservationDate >= CURRENT_DATE AND r.status IN (com.restaurant.model.enums.ReservationStatus.PENDING, com.restaurant.model.enums.ReservationStatus.CONFIRMED)";
    
    /**
     * Find customer by email (case-insensitive)
     */
    Optional<Customer> findByEmailIgnoreCase(String email);
    
    /**
     * Find customer by email (exact match)
     */
    Optional<Customer> findByEmail(String email);
    
    /**
     * Check if customer exists with given email (case-insensitive)
     */
    boolean existsByEmailIgnoreCase(String email);
    
    /**
     * Check if customer exists with given email (exact match)
     */
    boolean existsByEmail(String email);
    
    /**
     * Find customers by name (case-insensitive, contains)
     */
    @Query(QUERY_FIND_BY_NAME_CONTAINING)
    List<Customer> findByNameContainingIgnoreCase(@Param("name") String name);
    
    /**
     * Find customers by phone number
     */
    Optional<Customer> findByPhone(String phone);
    
    /**
     * Find customers who have made reservations
     */
    @Query(QUERY_FIND_CUSTOMERS_WITH_RESERVATIONS)
    List<Customer> findCustomersWithReservations();
    
    /**
     * Find customers without any reservations
     */
    @Query(QUERY_FIND_CUSTOMERS_WITHOUT_RESERVATIONS)
    List<Customer> findCustomersWithoutReservations();
    
    /**
     * Find top customers by number of reservations
     */
    @Query(QUERY_FIND_TOP_CUSTOMERS_BY_RESERVATION_COUNT)
    List<Object[]> findTopCustomersByReservationCount();
    
    /**
     * Find customers created within a date range
     */
    @Query(QUERY_FIND_BY_CREATED_AT_BETWEEN)
    List<Customer> findByCreatedAtBetween(
            @Param("startDate") java.time.LocalDateTime startDate,
            @Param("endDate") java.time.LocalDateTime endDate);
    
    /**
     * Count total customers
     */
    long count();
    
    /**
     * Count customers who made reservations in a date range
     */
    @Query(QUERY_COUNT_ACTIVE_CUSTOMERS_IN_PERIOD)
    long countActiveCustomersInPeriod(
            @Param("startDate") java.time.LocalDate startDate,
            @Param("endDate") java.time.LocalDate endDate);
    
    /**
     * Delete customers by email
     */
    void deleteByEmail(String email);
    
    /**
     * Delete customers without reservations
     */
    @Query(QUERY_DELETE_CUSTOMERS_WITHOUT_RESERVATIONS)
    int deleteCustomersWithoutReservations();
    
    /**
     * Find customers who have upcoming reservations
     */
    @Query(QUERY_FIND_CUSTOMERS_WITH_UPCOMING_RESERVATIONS)
    List<Customer> findCustomersWithUpcomingReservations();
}