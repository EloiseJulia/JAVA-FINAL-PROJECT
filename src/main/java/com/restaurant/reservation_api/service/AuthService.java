package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.AuthResponse;
import com.restaurant.reservation_api.dto.LoginRequest;
import com.restaurant.reservation_api.dto.RegisterRequest;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.entity.Role;
import com.restaurant.reservation_api.entity.User;
import com.restaurant.reservation_api.exception.DuplicateResourceException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {
    
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    
    public AuthService(UserRepository userRepository,
                      CustomerRepository customerRepository,
                      PasswordEncoder passwordEncoder,
                      JwtService jwtService) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new DuplicateResourceException("Username already exists");
        }
        
        if (customerRepository.findByEmail(request.email()).isPresent()) {
            throw new DuplicateResourceException("Email already exists");
        }
        
        Customer customer = new Customer(
            request.firstName(),
            request.lastName(),
            request.email(),
            request.phone()
        );
        Customer savedCustomer = customerRepository.save(customer);
        
        User user = new User(
            request.username(),
            passwordEncoder.encode(request.password()),
            Role.USER
        );
        user.setCustomer(savedCustomer);
        User savedUser = userRepository.save(user);
        
        String token = jwtService.generateToken(savedUser.getUsername(), savedUser.getRole().name());
        
        return new AuthResponse(token, savedUser.getUsername(), savedUser.getRole().name());
    }
    
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
            .orElseThrow(() -> new ResourceNotFoundException("Invalid username or password"));
        
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ResourceNotFoundException("Invalid username or password");
        }
        
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        
        return new AuthResponse(token, user.getUsername(), user.getRole().name());
    }
}

