package com.restaurant.service;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.entity.Customer;
import com.restaurant.repository.CustomerRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(@NonNull CustomerRepository customerRepository) {
        this.customerRepository = Objects.requireNonNull(customerRepository);
    }

    @NonNull
    public CustomerResponse createCustomer(@NonNull CreateCustomerRequest request) {
        validateCustomerRequest(request);
        checkDuplicateEmail(Objects.requireNonNull(request.getEmail()));
        Customer customer = buildCustomer(request);
        Customer saved = customerRepository.save(customer);
        return mapToCustomerResponse(saved);
    }

    @NonNull
    public CustomerResponse getCustomerById(@NonNull Long id) {
        Customer customer = Objects.requireNonNull(findCustomerById(id));
        return mapToCustomerResponse(customer);
    }

    @NonNull
    public List<CustomerResponse> getAllCustomers() {
        return Objects.requireNonNull(
                customerRepository.findAll()
                                .stream()
                                .map(this::mapToCustomerResponse)
                                .collect(Collectors.toList()));
    }

    @NonNull
    public CustomerResponse updateCustomer(@NonNull Long id,
                                           @NonNull CreateCustomerRequest request) {
        Customer customer = Objects.requireNonNull(findCustomerById(id));
        if (!Objects.requireNonNull(customer.getEmail())
                    .equals(request.getEmail())) {
            checkDuplicateEmail(Objects.requireNonNull(request.getEmail()));
        }
        updateCustomerDetails(customer, request);
        Customer updated = customerRepository.save(customer);
        return mapToCustomerResponse(updated);
    }

    public void deleteCustomer(@NonNull Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer", id);
        }
        customerRepository.deleteById(id);
    }

    @NonNull
    public CustomerResponse getCustomerByEmail(@NonNull String email) {
        Customer customer = Objects.requireNonNull(
                customerRepository.findByEmail(email)
                                  .orElseThrow(() -> new ResourceNotFoundException("Customer", email)));
        return mapToCustomerResponse(customer);
    }

    private void validateCustomerRequest(@NonNull CreateCustomerRequest request) {
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new ValidationException("Email is required");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new ValidationException("Name is required");
        }
    }

    private void checkDuplicateEmail(@NonNull String email) {
        if (customerRepository.existsByEmail(email)) {
            throw new ConflictException("Customer with email already exists: " + email);
        }
    }

    @NonNull
    private Customer findCustomerById(@NonNull Long id) {
        return Objects.requireNonNull(
                customerRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Customer", id))
        );
    }

    @NonNull
    private Customer buildCustomer(@NonNull CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        return customer;
    }

    private void updateCustomerDetails(@NonNull Customer customer,
                                       @NonNull CreateCustomerRequest request) {
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
    }

    @NonNull
    private CustomerResponse mapToCustomerResponse(@NonNull Customer customer) {
        return Objects.requireNonNull(
                CustomerResponse.builder()
                                .id(customer.getId())
                                .name(customer.getName())
                                .email(customer.getEmail())
                                .phone(customer.getPhone())
                                .createdAt(customer.getCreatedAt())
                                .build());
    }
}