package com.restaurant.repository;

import com.restaurant.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Customer entity.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Find customer by email (exact match)
    Optional<Customer> findByEmail(String email);

    // Find customers by name
    List<Customer> findByNameContainingIgnoreCase(String name);

    // Find customers by name + phone ending with last 4 digits
    Optional<Customer> findByNameContainingIgnoreCaseAndPhoneEndingWith(String name, String phoneSuffix);
}
