package com.restaurant.service;

import com.restaurant.dto.request.LoginRequest;
import com.restaurant.dto.request.RegisterUserRequest;
import com.restaurant.dto.response.AuthResponse;
import com.restaurant.entity.Customer;
import com.restaurant.entity.UserAccount;
import com.restaurant.enums.UserRole;
import com.restaurant.exception.ValidationException;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.UserAccountRepository;
import com.restaurant.security.JwtService;
import com.restaurant.security.UserAccountDetails;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.lang.NonNull;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserAccountRepository userAccountRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userAccountRepository = userAccountRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterUserRequest request) {
        ensureUsernameAvailable(request.username());
        ensureEmailAvailable(request.email());
        Customer customer = buildCustomer(request);
        customerRepository.save(customer);
        UserAccount account = buildAccount(request, customer);
        userAccountRepository.save(account);
        return buildResponse(UserAccountDetails.from(account));
    }

    public AuthResponse login(LoginRequest request) {
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                request.username(),
                request.password()
        );
        UserAccountDetails principal = (UserAccountDetails) authenticationManager
                .authenticate(token)
                .getPrincipal();
        return buildResponse(principal);
    }

    private void ensureUsernameAvailable(String username) {
        userAccountRepository
                .findByUsername(username)
                .ifPresent(existing -> {
                    throw new ValidationException("Username already exists");
                });
    }

    private void ensureEmailAvailable(String email) {
        customerRepository
                .findByEmail(email)
                .ifPresent(existing -> {
                    throw new ValidationException("Email already exists");
                });
    }

    @NonNull
    private Customer buildCustomer(RegisterUserRequest request) {
        Customer customer = new Customer();
        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        return customer;
    }

    @NonNull
    private UserAccount buildAccount(RegisterUserRequest request, Customer customer) {
        UserAccount account = new UserAccount();
        account.setUsername(request.username());
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        account.setRole(resolveRole(request));
        account.setCustomer(customer);
        return account;
    }

    private UserRole resolveRole(RegisterUserRequest request) {
        return request.role() != null ? request.role() : UserRole.USER;
    }

    @NonNull
    private AuthResponse buildResponse(UserAccountDetails details) {
        AuthResponse response = new AuthResponse();
        response.setUsername(details.getUsername());
        response.setCustomerId(details.getCustomerId());
        response.setRole(details.getRole().name());
        response.setToken(jwtService.generateToken(details));
        return response;
    }
}

