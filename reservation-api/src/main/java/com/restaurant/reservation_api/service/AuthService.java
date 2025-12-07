package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.dto.request.RegisterRequest;
import com.restaurant.reservation_api.dto.response.AuthResponse;
import com.restaurant.reservation_api.dto.response.TokenResponse;
import com.restaurant.reservation_api.exception.BusinessRuleException;
import com.restaurant.reservation_api.exception.ReservationConflictException;
import com.restaurant.reservation_api.model.User;
import com.restaurant.reservation_api.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository, JwtProvider jwtProvider) {
        this.userRepository = userRepository;
        this.jwtProvider = jwtProvider;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ReservationConflictException("Email already exists");
        }

        String hashed = passwordEncoder.encode(request.getPassword());
        User user = new User(request.getEmail(), hashed);
        user.setRole(User.UserRole.USER);
        user = userRepository.save(user);

        String token = jwtProvider.generateToken(user.getEmail(), user.getRole().toString());
        TokenResponse tr = new TokenResponse(token, jwtProvider.getTokenExpirationInSeconds());
        return new AuthResponse(user, tr);
    }

    public AuthResponse login(LoginRequest request) {
        Optional<User> uopt = userRepository.findByEmail(request.getEmail());
        if (uopt.isEmpty()) {
            throw new BusinessRuleException("Invalid credentials");
        }
        User user = uopt.get();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessRuleException("Invalid credentials");
        }
        String token = jwtProvider.generateToken(user.getEmail(), user.getRole().toString());
        TokenResponse tr = new TokenResponse(token, jwtProvider.getTokenExpirationInSeconds());
        return new AuthResponse(user, tr);
    }
}
