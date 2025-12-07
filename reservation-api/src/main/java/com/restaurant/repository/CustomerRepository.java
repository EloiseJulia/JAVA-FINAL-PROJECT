// repository/CustomerRepository.java
package com.restaurant.repository;

import com.restaurant.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByPhone(String phone);
    List<Customer> findByLastNameContainingIgnoreCase(String lastName);
    
    @Query("SELECT c FROM Customer c " +
           "WHERE LOWER(c.firstName) LIKE LOWER(CONCAT('%', :firstName, '%')) " +
           "AND LOWER(c.lastName) LIKE LOWER(CONCAT('%', :lastName, '%'))")
    List<Customer> findByFullNameContaining(
            @Param("firstName") String firstName,
            @Param("lastName") String lastName);
    
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    Optional<Customer> findByEmailAndPhone(String email, String phone);
    
    @Query("SELECT COUNT(DISTINCT r.customer) FROM Reservation r " +
           "WHERE r.status = 'COMPLETED'")
    long countActiveCustomers();
    @Query("SELECT c FROM Customer c " +
           "JOIN c.reservations r " +
           "WHERE r.status = 'COMPLETED' " +
           "GROUP BY c " +
           "HAVING COUNT(r) >= :minReservations")
    List<Customer> findVIPCustomers(@Param("minReservations") int minReservations);
}