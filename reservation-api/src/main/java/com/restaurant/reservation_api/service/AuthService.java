package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.dto.request.RegisterRequest;
import com.restaurant.reservation_api.dto.response.AuthResponse;
import com.restaurant.reservation_api.exception.AuthenticationException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Role;
import com.restaurant.reservation_api.model.User;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        validateRegistration(request);

        Customer customer = createCustomer(request);
        User user = createUser(request, customer);

        User savedUser = userRepository.save(user);
        String jwtToken = jwtService.generateToken(savedUser);

        return new AuthResponse(
                jwtToken,
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getRole(),
                customer != null ? customer.getId() : null);
    }

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(),
                            request.password()));
        } catch (Exception e) {
            throw new AuthenticationException("Invalid username or password");
        }

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new AuthenticationException("User not found"));

        String jwtToken = jwtService.generateToken(user);

        return new AuthResponse(
                jwtToken,
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCustomer() != null ? user.getCustomer().getId() : null);
    }

    private void validateRegistration(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username already exists");
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already registered");
        }

        if (request.role() == Role.CUSTOMER && customerRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already used by a customer");
        }
    }

    private Customer createCustomer(RegisterRequest request) {
        if (request.role() == Role.CUSTOMER) {
            Customer customer = new Customer();
            customer.setFullName(request.fullName());
            customer.setEmail(request.email());
            customer.setPhone(request.phone());
            return customerRepository.save(customer);
        }
        return null;
    }

    private User createUser(RegisterRequest request, Customer customer) {
        return User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role())
                .customer(customer)
                .build();
    }
}