package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.request.AuthLoginRequest;
import com.restaurant.reservation.dto.request.AuthRegisterRequest;
import com.restaurant.reservation.dto.response.AuthTokenResponse;
import com.restaurant.reservation.exception.BusinessConflictException;
import com.restaurant.reservation.model.Role;
import com.restaurant.reservation.model.User;
import com.restaurant.reservation.repository.UserRepository;
import com.restaurant.reservation.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.restaurant.reservation.service.CustomUserDetailsService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtUtil jwtUtil,
                       CustomUserDetailsService userDetailsService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    public AuthTokenResponse register(AuthRegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessConflictException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessConflictException("Email already taken");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER.nameWithoutPrefix());
        userRepository.save(user);
        String token = jwtUtil.generateToken(user.getUsername());
        return new AuthTokenResponse(token, user.getUsername(), user.getRole());
    }

    public AuthTokenResponse login(AuthLoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtUtil.generateToken(request.getUsername());
        String role = authentication.getAuthorities().stream().findFirst()
            .map(Object::toString).orElse("USER");
        return new AuthTokenResponse(token, request.getUsername(), role);
    }

    public AuthTokenResponse refresh(String bearerToken) {
        String token = resolveToken(bearerToken);
        String username;
        try {
            username = jwtUtil.extractUsername(token);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
        var userDetails = userDetailsService.loadUserByUsername(username);
        if (!jwtUtil.validateToken(token, userDetails)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
        String newToken = jwtUtil.generateToken(username);
        String role = userDetails.getAuthorities().stream().findFirst()
            .map(Object::toString).orElse("USER");
        return new AuthTokenResponse(newToken, username, role);
    }

    private String resolveToken(String bearer) {
        if (bearer != null && bearer.toLowerCase().startsWith("bearer ")) {
            return bearer.substring(7);
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authorization header missing Bearer token");
    }
}
