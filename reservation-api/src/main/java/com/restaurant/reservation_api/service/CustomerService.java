package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerResponse registerCustomer(CreateCustomerRequest request) {
        validateCustomerRequest(request);

        Customer customer = new Customer();
        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());

        Customer savedCustomer = customerRepository.save(customer);
        return mapToCustomerResponse(savedCustomer);
    }

    private void validateCustomerRequest(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new ConflictException("Customer with this email already exists");
        }

        if (request.fullName() == null || request.fullName().trim().isEmpty()) {
            throw new BusinessException("Full name is required");
        }

        if (request.email() == null || request.email().trim().isEmpty()) {
            throw new BusinessException("Email is required");
        }
    }

    public CustomerResponse getCustomerById(Long id) {
        Customer customer = findCustomerById(id);
        return mapToCustomerResponse(customer);
    }

    public CustomerResponse updateCustomer(Long id, CreateCustomerRequest request) {
        Customer customer = findCustomerById(id);

        if (!customer.getEmail().equals(request.email()) &&
                customerRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already in use by another customer");
        }

        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());

        Customer updatedCustomer = customerRepository.save(customer);
        return mapToCustomerResponse(updatedCustomer);
    }

    public void deleteCustomer(Long id) {
        Customer customer = findCustomerById(id);

        if (!customer.getReservations().isEmpty()) {
            throw new BusinessException("Cannot delete customer with existing reservations");
        }

        customerRepository.delete(customer);
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::mapToCustomerResponse)
                .collect(Collectors.toList());
    }

    private Customer findCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    private CustomerResponse mapToCustomerResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhone());
    }
}