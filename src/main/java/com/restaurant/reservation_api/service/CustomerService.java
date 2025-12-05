package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CreateCustomerRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerService {
    
    private final CustomerRepository customerRepository;
    
    @Autowired
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    public Customer createCustomer(CreateCustomerRequest request) {
        // Check if customer with same email or phone number already exists
        validateCustomerUniqueness(request.getEmail(), request.getPhoneNumber());
        
        // Map DTO fields to entity fields
        Customer customer = new Customer();
        customer.setCustomerName(request.getFirstName() + " " + request.getLastName());
        customer.setCustomerEmail(request.getEmail());
        customer.setCustomerMobile(request.getPhoneNumber());
        
        return customerRepository.save(customer);
    }
    
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }
    
    public Customer getCustomerByEmail(String email) {
        return customerRepository.findByCustomerEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "email", email));
    }
    
    public Customer updateCustomer(Long id, CreateCustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
        
        // Check for uniqueness conflicts (excluding current customer)
        validateCustomerUniquenessForUpdate(request.getEmail(), request.getPhoneNumber(), id);
        
        // Map DTO fields to entity fields
        customer.setCustomerName(request.getFirstName() + " " + request.getLastName());
        customer.setCustomerEmail(request.getEmail());
        customer.setCustomerMobile(request.getPhoneNumber());
        
        return customerRepository.save(customer);
    }
    
    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
        
        // Check if customer has active reservations
        if (!customer.getReservations().isEmpty()) {
            boolean hasActiveReservations = customer.getReservations().stream()
                    .anyMatch(reservation -> reservation.getReservationStatus().toString().equals("PENDING") || 
                                           reservation.getReservationStatus().toString().equals("CONFIRMED"));
            
            if (hasActiveReservations) {
                throw new ConflictException("Cannot delete customer with active reservations");
            }
        }
        
        customerRepository.delete(customer);
    }
    
    public List<Customer> searchCustomers(String keyword) {
        return customerRepository.searchByName(keyword);
    }
    
    public Optional<Customer> findCustomerByEmailOrPhone(String email, String phoneNumber) {
        List<Customer> customers = customerRepository.findByEmailOrPhoneNumber(email, phoneNumber);
        if (customers.isEmpty()) {
            return Optional.empty();
        }
        // Return the first match (email takes priority)
        return Optional.of(customers.get(0));
    }
    
    private void validateCustomerUniqueness(String email, String phoneNumber) {
        if (customerRepository.existsByCustomerEmail(email)) {
            throw new ConflictException("Customer with email '" + email + "' already exists");
        }
        
        if (customerRepository.existsByCustomerMobile(phoneNumber)) {
            throw new ConflictException("Customer with phone number '" + phoneNumber + "' already exists");
        }
    }
    
    private void validateCustomerUniquenessForUpdate(String email, String phoneNumber, Long currentCustomerId) {
        Optional<Customer> existingByEmail = customerRepository.findByCustomerEmail(email);
        if (existingByEmail.isPresent() && !existingByEmail.get().getCustomerId().equals(currentCustomerId)) {
            throw new ConflictException("Customer with email '" + email + "' already exists");
        }
        
        Optional<Customer> existingByPhone = customerRepository.findByCustomerMobile(phoneNumber);
        if (existingByPhone.isPresent() && !existingByPhone.get().getCustomerId().equals(currentCustomerId)) {
            throw new ConflictException("Customer with phone number '" + phoneNumber + "' already exists");
        }
    }
}