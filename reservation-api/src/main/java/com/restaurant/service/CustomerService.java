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

    public static final String ERROR_EMAIL_CANNOT_BE_NULL = "Email cannot be null";
    public static final String ERROR_EMAIL_CANNOT_BE_EMPTY = "Email cannot be empty";
    public static final String ERROR_EMAIL_IS_REQUIRED = "Email is required";
    public static final String ERROR_NAME_IS_REQUIRED = "Name is required";
    public static final String ERROR_EMAIL_ALREADY_EXISTS = "Customer with email already exists: ";
    public static final String ERROR_CUSTOMER_NOT_FOUND = "Customer";
    public static final String ERROR_CUSTOMER_WITH_EMAIL_NOT_FOUND = "Customer with email not found: ";
    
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
            throw new ResourceNotFoundException(ERROR_CUSTOMER_NOT_FOUND, id);
        }
        customerRepository.deleteById(id);
    }

    @NonNull
    public CustomerResponse getCustomerByEmail(@NonNull String email) {
        String trimmedEmail = Objects.requireNonNull(email, ERROR_EMAIL_CANNOT_BE_NULL).trim();
        if (trimmedEmail.isEmpty()) {
            throw new ValidationException(ERROR_EMAIL_CANNOT_BE_EMPTY);
        }
        Customer customer = Objects.requireNonNull(
                customerRepository.findByEmail(email)
                                  .orElseThrow(() -> new ResourceNotFoundException(ERROR_CUSTOMER_WITH_EMAIL_NOT_FOUND + email)));
        return mapToCustomerResponse(customer);
    }

    private void validateCustomerRequest(@NonNull CreateCustomerRequest request) {
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new ValidationException(ERROR_EMAIL_IS_REQUIRED);
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new ValidationException(ERROR_NAME_IS_REQUIRED);
        }
    }

    private void checkDuplicateEmail(@NonNull String email) {
        if (customerRepository.existsByEmail(email)) {
            throw new ConflictException(ERROR_EMAIL_ALREADY_EXISTS + email);
        }
    }

    @NonNull
    private Customer findCustomerById(@NonNull Long id) {
        return Objects.requireNonNull(
                customerRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(ERROR_CUSTOMER_NOT_FOUND, id))
        );
    }

    @NonNull
    private Customer buildCustomer(@NonNull CreateCustomerRequest request) {
        Customer customer = new Customer();
        updateCustomerDetails(customer, request);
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