package com.restaurant.service;

import com.restaurant.dto.CreateCustomerRequest;
import com.restaurant.dto.CustomerResponse;
import com.restaurant.dto.UpdateCustomerRequest;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Service for managing customers.
 */
@Service
@Transactional
@SuppressWarnings({"DataFlowIssue", "null"})
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        validateUnique(request.getEmail(), request.getPhoneNumber(), null);
        Customer customer = new Customer(request.getName(), request.getEmail(), request.getPhoneNumber());
        Customer saved = customerRepository.save(customer);
        return CustomerResponse.fromEntity(Objects.requireNonNull(saved));
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(CustomerResponse::fromEntity)
                .toList();
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public CustomerResponse getCustomer(Long id) {
        return CustomerResponse.fromEntity(findById(id));
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request) {
        Customer customer = findById(id);
        validateUnique(request.getEmail(), request.getPhoneNumber(), id);
        applyUpdates(customer, request);
        Customer saved = customerRepository.save(customer);
        return CustomerResponse.fromEntity(Objects.requireNonNull(saved));
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public void deleteCustomer(Long id) {
        Customer customer = findById(id);
        customerRepository.delete(customer);
    }

    @SuppressWarnings("DataFlowIssue")
    private Customer findById(Long id) {
        Objects.requireNonNull(id, "Customer id is required");
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
        return Objects.requireNonNull(customer);
    }

    private void validateUnique(String email, String phone, Long selfId) {
        if (email != null && customerRepository.existsByEmail(email)) {
            if (selfId == null || !customerRepository.findByEmail(email).orElseThrow().getId().equals(selfId)) {
                throw new ConflictException("Email already exists");
            }
        }
        if (phone != null && customerRepository.existsByPhoneNumber(phone)) {
            if (selfId == null || !customerRepository.findByPhoneNumber(phone).orElseThrow().getId().equals(selfId)) {
                throw new ConflictException("Phone number already exists");
            }
        }
    }

    private void applyUpdates(Customer customer, UpdateCustomerRequest request) {
        if (request.getName() != null) {
            customer.setName(request.getName());
        }
        if (request.getEmail() != null) {
            customer.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            customer.setPhoneNumber(request.getPhoneNumber());
        }
    }
}


