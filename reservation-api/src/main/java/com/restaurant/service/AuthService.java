package com.restaurant.service;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.request.LoginRequest;
import com.restaurant.dto.response.AuthResponse;
import com.restaurant.dto.response.CustomerResponse;
import com.restaurant.model.UserAccount;
import com.restaurant.repository.UserAccountRepository;
import com.restaurant.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final CustomerService customerService;
    private final UserAccountRepository userAccountRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(CustomerService customerService,
                       UserAccountRepository userAccountRepository,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.customerService = customerService;
        this.userAccountRepository = userAccountRepository;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(CreateCustomerRequest request) {
        CustomerResponse customer = customerService.createCustomer(request);
        UserAccount account = userAccountRepository.findByEmail(customer.email())
                .orElseThrow(() -> new IllegalStateException("User not created for email " + customer.email()));
        String token = jwtService.generateToken(account);
        Long customerId = account.getCustomer() != null ? account.getCustomer().getId() : null;
        return new AuthResponse(token, account.getRole().name(), customerId);
    }

    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
            UserAccount account = (UserAccount) authentication.getPrincipal();
            String token = jwtService.generateToken(account);
            Long customerId = account.getCustomer() != null ? account.getCustomer().getId() : null;
            return new AuthResponse(token, account.getRole().name(), customerId);
        } catch (AuthenticationException ex) {
            throw new com.restaurant.exception.BadRequestException("Invalid email or password");
        }
    }
}
