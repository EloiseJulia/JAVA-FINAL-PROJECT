package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.config.Constants;
import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.dto.request.RegisterRequest;
import com.restaurant.reservation_api.dto.response.AuthResponse;
import com.restaurant.reservation_api.exception.UnauthorizedException;
import com.restaurant.reservation_api.model.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
@Transactional
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final SecretKey secretKey;

    public AuthService(UserService userService,
                       PasswordEncoder passwordEncoder,
                       @Value("${jwt.secret}") String jwtSecret) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Registers a new user and returns a JWT token for authentication.
     */
    public AuthResponse register(RegisterRequest request) {
        User user = userService.createUser(request);
        String token = generateToken(user);
        return new AuthResponse(token, user.getUsername(), user.getRole().name());
    }

    /**
     * Authenticates a user with username and password, returns JWT token if valid.
     */
    public AuthResponse login(LoginRequest request) {
        User user = (User) userService.loadUserByUsername(request.username());

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        String token = generateToken(user);
        return new AuthResponse(token, user.getUsername(), user.getRole().name());
    }

    /**
     * Validates a JWT token and returns the associated user.
     * Throws UnauthorizedException if token is invalid or expired.
     */
    public User validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String username = claims.getSubject();
            return (User) userService.loadUserByUsername(username);
        } catch (Exception e) {
            throw new UnauthorizedException("Invalid or expired token");
        }
    }

    /**
     * Generates a JWT token for a user with username, role, and expiration time.
     */
    private String generateToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + Constants.JWT_EXPIRATION_MS);

        return Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(now)
                .expiration(expiryDate)
                .claim("role", user.getRole().name())
                .signWith(secretKey)
                .compact();
    }
}


