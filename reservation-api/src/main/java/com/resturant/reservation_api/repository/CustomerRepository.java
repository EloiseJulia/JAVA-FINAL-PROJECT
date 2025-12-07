package com.resturant.reservation_api.repository;

import com.resturant.reservation_api.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    // Find customer by email
    Optional<Customer> findByEmail(String email);
    
    // Find customer by phone number
    Optional<Customer> findByPhone(String phone);
    
    // Find customers by name (fuzzy matching)
    List<Customer> findByNameContaining(String name);
    
    // Check if email already exists
    boolean existsByEmail(String email);
    
    // Check if phone number already exists
    boolean existsByPhone(String phone);
    
    // Find customer by email or phone
    Optional<Customer> findByEmailOrPhone(String email, String phone);
    
    // Find customers with active reservations
    @Query("SELECT DISTINCT c FROM Customer c " +
           "JOIN c.reservations r " +
           "WHERE r.status IN ('PENDING', 'CONFIRMED')")
    List<Customer> findCustomersWithActiveReservations();
    
    // Find customers with most reservations (Top N)
    @Query("SELECT c FROM Customer c " +
           "LEFT JOIN c.reservations r " +
           "GROUP BY c " +
           "ORDER BY COUNT(r) DESC")
    List<Customer> findTopCustomersByReservationCount();
    
    // Count total reservations by customer ID
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.customer.id = :customerId")
    long countReservationsByCustomerId(@Param("customerId") Long customerId);
    
    // Count active reservations by customer ID
    @Query("SELECT COUNT(r) FROM Reservation r " +
           "WHERE r.customer.id = :customerId " +
           "AND r.status IN ('PENDING', 'CONFIRMED')")
    long countActiveReservationsByCustomerId(@Param("customerId") Long customerId);
}
