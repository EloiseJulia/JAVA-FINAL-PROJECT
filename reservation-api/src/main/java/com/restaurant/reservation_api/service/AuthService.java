package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.config.JwtUtil;
import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.dto.request.RegisterRequest;
import com.restaurant.reservation_api.dto.response.AuthResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Role;
import com.restaurant.reservation_api.model.UserAccount;
import com.restaurant.reservation_api.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for user authentication operations.
 */
@Service
@Transactional
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(
        UserAccountRepository userAccountRepository,
        PasswordEncoder passwordEncoder,
        JwtUtil jwtUtil
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest request) {
        validateUniqueUsername(request.username());
        validateUniqueEmail(request.email());

        UserAccount user = new UserAccount(
            request.username(),
            passwordEncoder.encode(request.password()),
            request.email(),
            Role.ROLE_USER
        );

        UserAccount saved = userAccountRepository.save(user);
        String token = jwtUtil.generateToken(saved.getUsername(), saved.getRole().name());

        return new AuthResponse(token, saved.getUsername(), saved.getRole().name(), "Registration successful");
    }

    public AuthResponse login(LoginRequest request) {
        UserAccount user = userAccountRepository.findByUsername(request.username())
            .orElseThrow(() -> new ValidationException("Invalid username or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ValidationException("Invalid username or password");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponse(token, user.getUsername(), user.getRole().name(), "Login successful");
    }

    private void validateUniqueUsername(String username) {
        if (userAccountRepository.existsByUsername(username)) {
            throw new ConflictException("Username already exists: " + username);
        }
    }

    private void validateUniqueEmail(String email) {
        if (userAccountRepository.existsByEmail(email)) {
            throw new ConflictException("Email already registered: " + email);
        }
    }
}

