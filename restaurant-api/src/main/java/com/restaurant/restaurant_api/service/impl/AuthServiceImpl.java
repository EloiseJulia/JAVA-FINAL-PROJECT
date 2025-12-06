package com.restaurant.restaurant_api.service.impl;

import com.restaurant.restaurant_api.exception.UnauthorizedException;
import com.restaurant.restaurant_api.model.entity.Customer;
import com.restaurant.restaurant_api.repository.CustomerRepository;
import com.restaurant.restaurant_api.service.AuthService;
import com.restaurant.restaurant_api.config.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final CustomerRepository customerRepository;
    private final JwtService jwtService;

    @Autowired
    public AuthServiceImpl(CustomerRepository customerRepository, JwtService jwtService) {
        this.customerRepository = customerRepository;
        this.jwtService = jwtService;
    }

    @Override
    public Customer authenticate(String email, String password) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!customer.getPassword().equals(password)) {
            throw new UnauthorizedException("Invalid credentials");
        }

        return customer;
    }

    @Override
    public String generateToken(Customer customer) {
        return jwtService.generateToken(customer.getEmail());
    }

    @Override
    public boolean validateToken(String token) {
        return jwtService.validateToken(token);
    }
}
