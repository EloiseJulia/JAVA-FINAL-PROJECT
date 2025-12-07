// File: src/main/java/com/restaurant/reservation_api/service/CustomerService.java
package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CustomerRequest;
import com.restaurant.reservation_api.dto.CustomerResponse;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.exception.BusinessRuleException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerService {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Transactional
    public Customer createCustomer(CustomerRequest request) {
        // Check if phone already exists
        if (customerRepository.existsByPhone(request.getPhone())) {
            throw new BusinessRuleException("Customer with phone " + request.getPhone() + " already exists");
        }
        
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());
        
        return customerRepository.save(customer);
    }
    
    public List<Customer> findAllCustomers() {
        return customerRepository.findAll();
    }
    
    public Optional<Customer> findCustomerById(Long id) {
        return customerRepository.findById(id);
    }
    
    public Optional<Customer> findCustomerByPhone(String phone) {
        return customerRepository.findByPhone(phone);
    }
    
    @Transactional
    public Customer updateCustomer(Long id, CustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        
        // Check if phone is being changed and already exists
        if (!customer.getPhone().equals(request.getPhone()) && 
            customerRepository.existsByPhone(request.getPhone())) {
            throw new BusinessRuleException("Customer with phone " + request.getPhone() + " already exists");
        }
        
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());
        
        return customerRepository.save(customer);
    }
    
    @Transactional
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
    }
    
    public CustomerResponse convertToResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse(
            customer.getId(),
            customer.getName(),
            customer.getPhone(),
            customer.getEmail()
        );
        
        // Convert reservations to summary
        if (customer.getReservations() != null) {
            List<CustomerResponse.ReservationSummary> summaries = customer.getReservations().stream()
                .map(this::convertReservationToSummary)
                .collect(Collectors.toList());
            response.setReservations(summaries);
        }
        
        return response;
    }
    
    private CustomerResponse.ReservationSummary convertReservationToSummary(Reservation reservation) {
        CustomerResponse.ReservationSummary summary = new CustomerResponse.ReservationSummary();
        summary.setId(reservation.getId());
        summary.setReservationTime(reservation.getReservationTime().toString());
        summary.setStatus(reservation.getStatus().toString());
        summary.setGuests(reservation.getGuests());
        
        if (reservation.getRestaurant() != null) {
            summary.setRestaurantName(reservation.getRestaurant().getName());
        }
        
        return summary;
    }
}