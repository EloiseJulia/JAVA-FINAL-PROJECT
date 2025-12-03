// repository/CustomerRepository.java
package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    @Query("SELECT c FROM Customer c ORDER BY c.name")
    List<Customer> findAllOrderByName();

    Optional<Customer> findByEmail(String email);

    boolean existsByEmail(String email);
}