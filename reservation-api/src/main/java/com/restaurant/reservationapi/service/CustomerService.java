package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateCustomerRequest;
import com.restaurant.reservationapi.dto.request.UpdateCustomerRequest;
import com.restaurant.reservationapi.dto.response.CustomerResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.util.DtoConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private DtoConverter dtoConverter;

    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        validateEmailUniqueness(request.getEmail());
        Customer customer = createCustomerFromRequest(request);
        Customer savedCustomer = customerRepository.save(customer);
        return dtoConverter.toCustomerResponse(savedCustomer);
    }

    public CustomerResponse getCustomerById(Long id) {
        Customer customer = findCustomerById(id);
        return dtoConverter.toCustomerResponse(customer);
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAllOrderByName().stream()
                .map(dtoConverter::toCustomerResponse)
                .collect(Collectors.toList());
    }

    public CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request) {
        Customer customer = findCustomerById(id);

        if (!customer.getEmail().equals(request.getEmail())) {
            validateEmailUniqueness(request.getEmail());
        }

        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());

        Customer updatedCustomer = customerRepository.save(customer);
        return dtoConverter.toCustomerResponse(updatedCustomer);
    }

    private void validateEmailUniqueness(String email) {
        if (customerRepository.existsByEmail(email)) {
            throw new ConflictException("Email already registered: " + email);
        }
    }

    private Customer createCustomerFromRequest(CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        return customer;
    }

    private Customer findCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found, ID: " + id));
    }
}
