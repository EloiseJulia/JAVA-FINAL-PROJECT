package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.util.ResponseMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;


@Service
@Transactional
public class CustomerService {
    
    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;
    private final ResponseMapper responseMapper;
    

    public CustomerService(CustomerRepository customerRepository, 
                          ReservationRepository reservationRepository,
                          ResponseMapper responseMapper) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
        this.responseMapper = responseMapper;
    }
    

    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        validateEmailUniqueness(request.getEmail());
        
        Customer customer = createCustomerFromRequest(request);
        Customer savedCustomer = customerRepository.save(customer);
        
        return mapToResponse(savedCustomer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = findCustomerById(id);
        return mapToResponse(customer);
    }
    

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    
    @Transactional(readOnly = true)
    public boolean customerExistsByEmail(String email) {
        return customerRepository.existsByEmail(email);
    }
    


    @Transactional(readOnly = true)
    public java.util.Optional<Customer> findCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }
    

    private void validateEmailUniqueness(String email) {
        if (customerRepository.existsByEmail(email)) {
            throw ConflictException.forEmailAlreadyExists(email);
        }
    }
    

    private Customer createCustomerFromRequest(CreateCustomerRequest request) {
        return new Customer(
            request.getName(),
            request.getEmail(),
            request.getPhone()
        );
    }
    

    private Customer findCustomerById(Long id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> ResourceNotFoundException.forCustomer(id));
    }
    

    private CustomerResponse mapToResponse(Customer customer) {
        return responseMapper.mapToCustomerResponse(customer);
    }
}