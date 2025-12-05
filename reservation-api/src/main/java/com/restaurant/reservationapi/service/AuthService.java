package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.LoginRequest;
import com.restaurant.reservationapi.dto.request.RegisterRequest;
import com.restaurant.reservationapi.dto.response.AuthResponse;
import com.restaurant.reservationapi.dto.response.CustomerResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.model.Role;
import com.restaurant.reservationapi.model.User;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.UserRepository;
import com.restaurant.reservationapi.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication Service
 * Contains all business logic for user authentication and registration
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    /**
     * Register a new user with associated customer profile
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        validateUsernameUniqueness(request.getUsername());
        validateEmailUniqueness(request.getEmail());

        User user = createUser(request);
        userRepository.save(user);

        Customer customer = createCustomerProfile(request, user);
        customerRepository.save(customer);

        return generateAuthResponse(user, null);
    }

    /**
     * Authenticate user and generate JWT token
     */
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticateUser(request);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtTokenProvider.generateToken(userDetails);

        User user = findUserByUsername(request.getUsername());
        CustomerResponse customerResponse = getCustomerResponseForUser(user);

        return new AuthResponse(
                token,
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                customerResponse
        );
    }

    /**
     * Get current authenticated user information
     */
    public AuthResponse getCurrentUserInfo(String username) {
        User user = findUserByUsername(username);
        CustomerResponse customerResponse = getCustomerResponseForUser(user);

        return new AuthResponse(
                null, // Don't return token for info endpoint
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                customerResponse
        );
    }

    // -------- Private Helper Methods --------

    private void validateUsernameUniqueness(String username) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new ConflictException("Username is already taken");
        }
    }

    private void validateEmailUniqueness(String email) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new ConflictException("Email is already in use");
        }
    }

    private User createUser(RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        user.setEnabled(true);
        return user;
    }

    private Customer createCustomerProfile(RegisterRequest request, User user) {
        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        customer.setUser(user);
        return customer;
    }

    private Authentication authenticateUser(LoginRequest request) {
        return authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
    }

    private User findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with username: " + username));
    }

    private CustomerResponse getCustomerResponseForUser(User user) {
        return customerRepository.findByUserId(user.getId())
                .map(this::mapToCustomerResponse)
                .orElse(null);
    }

    private CustomerResponse mapToCustomerResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhoneNumber()
        );
    }

    private AuthResponse generateAuthResponse(User user, String token) {
        CustomerResponse customerResponse = getCustomerResponseForUser(user);
        return new AuthResponse(
                token,
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                customerResponse
        );
    }
}
