// File: src/main/java/com/restaurant/reservation_api/repository/CustomerRepository.java
package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    Optional<Customer> findByPhone(String phone);
    
    Optional<Customer> findByEmail(String email);
    
    boolean existsByPhone(String phone);
}