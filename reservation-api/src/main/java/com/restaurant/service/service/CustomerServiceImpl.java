package com.restaurant.service;

import com.restaurant.dto.mapper.DtoMapper;
import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {
    
    private final CustomerRepository customerRepository;
    
    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    @Override
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepository.findByEmail(request.email()).isPresent()) {
            throw new ConflictException("Customer with email " + request.email() + " already exists");
        }
        
        Customer customer = new Customer(
                request.name(),
                request.email(),
                request.phone()
        );
        
        Customer savedCustomer = customerRepository.save(customer);
        return DtoMapper.toCustomerResponse(savedCustomer);
    }
    
    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
        return DtoMapper.toCustomerResponse(customer);
    }
}

