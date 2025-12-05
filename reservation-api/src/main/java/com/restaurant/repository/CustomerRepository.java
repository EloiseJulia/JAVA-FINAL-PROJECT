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
    @Query("SELECT c FROM Customer c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Customer> findByNameContainingIgnoreCase(@Param("name") String name);
    
    /**
     * Find customers by phone number
     */
    Optional<Customer> findByPhone(String phone);
    
    /**
     * Find customers who have made reservations
     */
    @Query("SELECT DISTINCT c FROM Customer c WHERE EXISTS (SELECT 1 FROM Reservation r WHERE r.customer = c)")
    List<Customer> findCustomersWithReservations();
    
    /**
     * Find customers without any reservations
     */
    @Query("SELECT c FROM Customer c WHERE NOT EXISTS (SELECT 1 FROM Reservation r WHERE r.customer = c)")
    List<Customer> findCustomersWithoutReservations();
    
    /**
     * Find top customers by number of reservations
     */
    @Query("SELECT c, COUNT(r) as reservationCount FROM Customer c LEFT JOIN Reservation r ON c.id = r.customer.id " +
           "GROUP BY c.id ORDER BY reservationCount DESC")
    List<Object[]> findTopCustomersByReservationCount();
    
    /**
     * Find customers created within a date range
     */
    @Query("SELECT c FROM Customer c WHERE c.createdAt BETWEEN :startDate AND :endDate")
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
    @Query("SELECT COUNT(DISTINCT c) FROM Customer c JOIN Reservation r ON c.id = r.customer.id " +
           "WHERE r.reservationDate BETWEEN :startDate AND :endDate")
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
    @Query("DELETE FROM Customer c WHERE NOT EXISTS (SELECT 1 FROM Reservation r WHERE r.customer = c)")
    int deleteCustomersWithoutReservations();
    
    /**
     * Find customers who have upcoming reservations
     */
    @Query("SELECT DISTINCT c FROM Customer c JOIN Reservation r ON c.id = r.customer.id " +
           "WHERE r.reservationDate >= CURRENT_DATE " +
           "AND r.status IN (com.restaurant.model.enums.ReservationStatus.PENDING, " +
           "com.restaurant.model.enums.ReservationStatus.CONFIRMED)")
    List<Customer> findCustomersWithUpcomingReservations();
}