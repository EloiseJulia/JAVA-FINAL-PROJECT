package com.restaurant.restaurant_api.service.impl;

import com.restaurant.restaurant_api.config.JwtService;
import com.restaurant.restaurant_api.dto.request.auth.LoginRequest;
import com.restaurant.restaurant_api.dto.request.auth.RegisterRequest;
import com.restaurant.restaurant_api.dto.response.auth.AuthResponse;
import com.restaurant.restaurant_api.dto.response.auth.JwtResponse;
import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.UnauthorizedException;
import com.restaurant.restaurant_api.model.entity.Customer;
import com.restaurant.restaurant_api.model.enums.UserRole;
import com.restaurant.restaurant_api.repository.CustomerRepository;
import com.restaurant.restaurant_api.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final CustomerRepository customerRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(
            CustomerRepository customerRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Customer authenticate(String email, String password) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(password, customer.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return customer;
    }

    @Override
    public String generateToken(Customer user) {
        return jwtService.generateToken(user.getEmail());
    }

    @Override
    public boolean validateToken(String token) {
        return jwtService.validateToken(token);
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest registerRequest) {
        if (customerRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            throw new ConflictException("Email already registered: " + registerRequest.getEmail());
        }

        String encodedPassword = passwordEncoder.encode(registerRequest.getPassword());

        Customer customer = new Customer(
                registerRequest.getFirstName(),
                registerRequest.getLastName(),
                registerRequest.getEmail(),
                registerRequest.getPhone(),
                encodedPassword,
                UserRole.CUSTOMER);

        Customer savedCustomer = customerRepository.save(customer);

        AuthResponse response = new AuthResponse();
        response.setId(savedCustomer.getId());
        response.setFirstName(savedCustomer.getFirstName());
        response.setLastName(savedCustomer.getLastName());
        response.setEmail(savedCustomer.getEmail());
        response.setPhone(savedCustomer.getPhone());
        response.setRole(savedCustomer.getRole());
        response.setMessage("Registration successful");

        return response;
    }

    @Override
    public JwtResponse login(LoginRequest loginRequest) {
        Customer customer = authenticate(loginRequest.getEmail(), loginRequest.getPassword());
        String token = generateToken(customer);

        JwtResponse response = new JwtResponse();
        response.setAccessToken(token);
        response.setTokenType("Bearer");
        response.setUserId(customer.getId());
        response.setEmail(customer.getEmail());
        response.setRole(customer.getRole());
        response.setMessage("Login successful");

        return response;
    }
}