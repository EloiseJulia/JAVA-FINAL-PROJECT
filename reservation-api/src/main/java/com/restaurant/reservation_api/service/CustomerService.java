package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CustomerRegisterRequest;
import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.dto.response.AuthResponse;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.security.JwtUtils;
import com.restaurant.reservation_api.constant.RoleConstants;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public CustomerService(CustomerRepository customerRepository, 
                           PasswordEncoder passwordEncoder,
                           JwtUtils jwtUtils) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    public Customer registerCustomer(CustomerRegisterRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already registered: " + request.getEmail());
        }

        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        
        String role = request.getEmail().toLowerCase().contains("admin") 
                      ? RoleConstants.ROLE_ADMIN 
                      : RoleConstants.ROLE_USER;
        customer.setRole(role);
        
        customer.setPassword(passwordEncoder.encode(request.getPassword()));
        
        return customerRepository.save(customer);
    }

    // logo in 
    public AuthResponse login(LoginRequest request) {
        Customer customer = customerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), customer.getPassword())) {
            throw new BusinessException("Invalid password");
        }

        String token = jwtUtils.generateToken(customer.getEmail(), customer.getRole());
        return new AuthResponse(token, customer.getRole());
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
    }
}