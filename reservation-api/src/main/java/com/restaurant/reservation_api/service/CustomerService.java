package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;


@Service
@Transactional
public class CustomerService {
    
    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;
    

    public CustomerService(CustomerRepository customerRepository, 
                          ReservationRepository reservationRepository) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
    }
    

    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw ConflictException.forEmailAlreadyExists(request.getEmail());
        }
        
        Customer customer = new Customer(
            request.getName(),
            request.getEmail(),
            request.getPhone()
        );
        
        Customer savedCustomer = customerRepository.save(customer);
        return mapToResponse(savedCustomer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> ResourceNotFoundException.forCustomer(id));
        
        return mapToResponse(customer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    

    private CustomerResponse mapToResponse(Customer customer) {
        Integer totalReservations = reservationRepository
            .findByCustomerId(customer.getId()).size();
        
        return CustomerResponse.builder()
            .id(customer.getId())
            .name(customer.getName())
            .email(customer.getEmail())
            .phone(customer.getPhone())
            .totalReservations(totalReservations)
            .build();
    }

    @Transactional(readOnly = true)
    public boolean customerExistsByEmail(String email) {
        return customerRepository.existsByEmail(email);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<Customer> findCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }
}