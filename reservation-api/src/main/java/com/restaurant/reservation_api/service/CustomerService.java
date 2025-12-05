package com.restaurant.reservation_api.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.dto.response.LoginResponse;
import com.restaurant.reservation_api.enums.Role;
import com.restaurant.reservation_api.dto.request.RegisterRequest;
import com.restaurant.reservation_api.exception.BadRequestException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.util.JwtUtil;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(RegisterRequest request) {
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("Email already registered");
        }
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        Customer customer = new Customer(
                request.getUserName(),
                request.getEmail(),
                encodedPassword);

        customer.setRole(Role.CUSTOMER);

        customerRepository.save(customer);
    }

    public LoginResponse login(LoginRequest request) {
        Customer customer = customerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));

        if (!passwordEncoder.matches(request.getPassword(), customer.getPassword())) {
            throw new BadRequestException("Invalid password");
        }

        String token = jwtUtil.generateToken(customer.getEmail());

        return new LoginResponse(
                token,
                customer.getId(),
                customer.getUserName(),
                customer.getRole().name());
    }

    public CustomerResponse getMyProfile(UserDetails userDetails) {
        Customer customer = customerRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));

        return new CustomerResponse(
                customer.getId(),
                customer.getUserName(),
                customer.getEmail(),
                customer.getRole().name());
    }
}
