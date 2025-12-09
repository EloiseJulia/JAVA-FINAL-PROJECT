package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.dto.request.RefreshTokenRequest;
import com.restaurant.reservation_api.dto.request.RegisterRequest;
import com.restaurant.reservation_api.dto.response.AuthResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Role;
import com.restaurant.reservation_api.model.RoleName;
import com.restaurant.reservation_api.model.UserAccount;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.RoleRepository;
import com.restaurant.reservation_api.repository.UserAccountRepository;
import com.restaurant.reservation_api.security.JwtService;
import com.restaurant.reservation_api.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserAccountRepository userAccountRepository, RoleRepository roleRepository,
            CustomerRepository customerRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.userAccountRepository = userAccountRepository;
        this.roleRepository = roleRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userAccountRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email has already been registered.");
        }

        Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseThrow(() -> new ValidationException("USER role is missing."));

        UserAccount user = new UserAccount();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.addRole(userRole);

        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());

        user.setCustomer(customer);

        UserAccount savedUser = userAccountRepository.save(user);
        return buildAuthResponse(UserPrincipal.fromUser(savedUser));
    }

    public AuthResponse login(LoginRequest request) {
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                request.getEmail(), request.getPassword());
        authenticationManager.authenticate(authenticationToken);

        UserAccount user = userAccountRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + request.getEmail()));

        return buildAuthResponse(UserPrincipal.fromUser(user));
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        if (!jwtService.isRefreshToken(request.getRefreshToken())) {
            throw new ValidationException("Invalid refresh token.");
        }

        String username = jwtService.extractUsername(request.getRefreshToken());
        UserAccount user = userAccountRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));

        if (!jwtService.isTokenValid(request.getRefreshToken(), UserPrincipal.fromUser(user))) {
            throw new ValidationException("Refresh token is expired or invalid.");
        }

        return buildAuthResponse(UserPrincipal.fromUser(user));
    }

    private AuthResponse buildAuthResponse(UserPrincipal principal) {
        AuthResponse response = new AuthResponse();
        response.setEmail(principal.getUsername());
        response.setUserId(principal.getId());
        response.setCustomerId(principal.getCustomerId());
        response.setRoles(principal.getRoles());
        response.setAccessToken(jwtService.generateAccessToken(principal));
        response.setRefreshToken(jwtService.generateRefreshToken(principal));
        response.setExpiresIn(jwtService.getAccessTokenTtlMillis());
        return response;
    }
}

