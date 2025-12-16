package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.AuthLoginRequestDTO;
import com.restaurant.reservationapi.dto.request.AuthRegisterRequestDTO;
import com.restaurant.reservationapi.dto.response.AuthResponseDTO;
import com.restaurant.reservationapi.dto.response.CustomerResponseDTO;
import com.restaurant.reservationapi.exception.BusinessException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.model.UserRole;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.service.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponseDTO register(AuthRegisterRequestDTO request) {
        customerRepository.findByEmail(request.email()).ifPresent(c -> {
            throw new BusinessException("Email is already registered");
        });

        Customer customer = Customer.builder()
                .email(request.email())
                .name(request.name())
                .phone(request.phone())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(UserRole.CUSTOMER)
                .build();

        Customer saved = customerRepository.save(customer);
        String token = jwtService.generateToken(saved.getEmail());
        return new AuthResponseDTO(token, saved.getId(), saved.getEmail(), saved.getName());
    }

    public AuthResponseDTO login(AuthLoginRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        Customer customer = customerRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException("Invalid credentials"));

        String token = jwtService.generateToken(customer.getEmail());
        return new AuthResponseDTO(token, customer.getId(), customer.getEmail(), customer.getName());
    }

    @Transactional(readOnly = true)
    public CustomerResponseDTO getCurrentCustomer(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Customer not found for email: " + email));
        return new CustomerResponseDTO(customer.getId(), customer.getEmail(), customer.getName(), customer.getPhone());
    }
}



