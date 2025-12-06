package com.restaurant.repository;

import com.restaurant.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Customer entity.
 * Provides CRUD operations and custom query methods for customer management.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Find a customer by their email address.
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Check if a customer exists with the given email.
     */
    boolean existsByEmail(String email);

    /**
     * Find a customer by phone number.
     */
    Optional<Customer> findByPhone(String phone);
}
