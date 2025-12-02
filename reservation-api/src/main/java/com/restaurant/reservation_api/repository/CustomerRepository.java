package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Customer entity
 * Provides CRUD operations and custom query methods for customers
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    /**
     * Find a customer by email address
     * 
     * @param email the customer's email
     * @return the customer if found, null otherwise
     */
    Customer findByEmail(String email);
}
