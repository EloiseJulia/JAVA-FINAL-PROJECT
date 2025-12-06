package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateCustomerRequest;
import com.restaurant.reservationapi.dto.response.CustomerResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final com.restaurant.reservationapi.repository.UserRepository userRepository;

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        validateEmailNotExists(request.getEmail());

        Customer customer = buildCustomerFromRequest(request);
        linkToAuthenticatedUser(customer);

        Customer saved = customerRepository.save(customer);
        return mapToResponse(saved);
    }

    private void validateEmailNotExists(String email) {
        if (customerRepository.findByEmail(email).isPresent()) {
            throw new ConflictException(
                    "Customer with email " + email + " already exists");
        }
    }

    private Customer buildCustomerFromRequest(CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        return customer;
    }

    private void linkToAuthenticatedUser(Customer customer) {
        String username = SecurityUtils.getCurrentUsername();
        if (username == null) {
            return;
        }

        com.restaurant.reservationapi.model.User user = 
                userRepository.findByUsername(username).orElse(null);
        
        if (user != null) {
            validateUserHasNoCustomerProfile(user.getId());
            customer.setUser(user);
        }
    }

    private void validateUserHasNoCustomerProfile(Long userId) {
        if (customerRepository.findByUserId(userId).isPresent()) {
            throw new ConflictException(
                    "User already has a customer profile. " +
                    "Please update your existing profile instead.");
        }
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CreateCustomerRequest request) {
        Customer customer = findCustomerOrThrow(id);
        
        // Check ownership or Admin
        checkOwnershipOrAdmin(customer);

        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());

        Customer updated = customerRepository.save(customer);
        return mapToResponse(updated);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = findCustomerOrThrow(id);
        
        // Check ownership or Admin
        checkOwnershipOrAdmin(customer);
        
        return mapToResponse(customer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        SecurityUtils.requireAdmin();

        return customerRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private void checkOwnershipOrAdmin(Customer customer) {
        SecurityUtils.requireAuthentication();

        if (SecurityUtils.isAdmin()) {
            return;
        }

        String currentUsername = SecurityUtils.getCurrentUsername();
        if (customer.getUser() == null || 
            !customer.getUser().getUsername().equals(currentUsername)) {
            throw new AccessDeniedException(
                    "Access denied: You can only access your own profile");
        }
    }

    @Transactional(readOnly = true)
    public Customer findCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + id));
    }

    private CustomerResponse mapToResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhoneNumber());
    }
}
