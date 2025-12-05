package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    Optional<Customer> findByCustomerEmail(String customerEmail);
    
    Optional<Customer> findByCustomerMobile(String customerMobile);
    
    @Query("SELECT c FROM Customer c WHERE LOWER(c.customerName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Customer> searchByName(@Param("keyword") String keyword);
    
    boolean existsByCustomerEmail(String customerEmail);
    
    boolean existsByCustomerMobile(String customerMobile);
    
    @Query("SELECT c FROM Customer c WHERE c.customerEmail = :email OR c.customerMobile = :phoneNumber")
    List<Customer> findByEmailOrPhoneNumber(@Param("email") String email, @Param("phoneNumber") String phoneNumber);
}