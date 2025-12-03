package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    // Create new customer
    public Customer createCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    // Get customer by id
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    // Get all reservations of a customer
    public List<Reservation> getReservationsByCustomer(Long customerId) {
        Customer customer = getCustomerById(customerId);
        return customer.getReservations();
    }
}