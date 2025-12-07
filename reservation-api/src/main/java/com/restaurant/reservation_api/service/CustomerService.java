package com.restaurant.reservation_api.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import static com.restaurant.reservation_api.service.constant.RestaurantConstants.ERROR_CUSTOMER_NOT_FOUND;
import static com.restaurant.reservation_api.service.constant.RestaurantConstants.ERROR_EMAIL_ALREADY_EXISTS;

@Service
@Transactional
public class CustomerService {
    
    private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);
    
    private final CustomerRepository customerRepository;
    
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    public Customer registerCustomer(CreateCustomerRequest request) {
        logger.debug("Registering new customer with email: {}", request.getEmail());
        
        validateEmailNotExists(request.getEmail());
        
        Customer customer = new Customer(
                request.getName(),
                request.getEmail(),
                request.getPhoneNumber()
        );
        
        return customerRepository.save(customer);
    }
    
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        logger.debug("Fetching customer with id: {}", id);
        
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_CUSTOMER_NOT_FOUND + id));
        
        return mapToResponse(customer);
    }
    
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        logger.debug("Fetching all customers");
        return customerRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    private CustomerResponse mapToResponse(Customer customer) {
        int totalReservations = customer.getReservations() != null ? 
                customer.getReservations().size() : 0;
        
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getRegistrationDate(),
                totalReservations
        );
    }
    
    private void validateEmailNotExists(String email) {
        if (customerRepository.existsByEmail(email)) {
            throw new ConflictException(ERROR_EMAIL_ALREADY_EXISTS);
        }
    }
}