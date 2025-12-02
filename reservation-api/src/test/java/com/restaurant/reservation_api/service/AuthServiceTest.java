package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.dto.request.RegisterRequest;
import com.restaurant.reservation_api.exception.UnauthorizedException;
import com.restaurant.reservation_api.model.entity.User;
import com.restaurant.reservation_api.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthService authService;

    private User user;
    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        String jwtSecret = "mySecretKeyForJWTTokenGenerationAndValidationMustBeAtLeast256BitsLong";
        authService = new AuthService(userService, passwordEncoder, jwtSecret);

        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.USER);

        registerRequest = new RegisterRequest("newuser", "new@example.com", "password123");
        loginRequest = new LoginRequest("testuser", "password123");
    }

    @Test
    void register_success() {
        User newUser = new User();
        newUser.setUsername(registerRequest.username());
        newUser.setRole(Role.USER);

        when(userService.createUser(registerRequest)).thenReturn(newUser);

        var response = authService.register(registerRequest);

        assertNotNull(response);
        assertNotNull(response.token());
        assertEquals(registerRequest.username(), response.username());
        verify(userService).createUser(registerRequest);
    }

    @Test
    void login_success() {
        when(userService.loadUserByUsername("testuser")).thenReturn(user);
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);

        var response = authService.login(loginRequest);

        assertNotNull(response);
        assertNotNull(response.token());
        assertEquals("testuser", response.username());
    }

    @Test
    void login_throwsException_whenInvalidCredentials() {
        when(userService.loadUserByUsername("testuser")).thenReturn(user);
        when(passwordEncoder.matches("wrongpassword", "encodedPassword")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authService.login(
                new LoginRequest("testuser", "wrongpassword")));
    }

    @Test
    void validateToken_throwsException_whenInvalidToken() {
        assertThrows(UnauthorizedException.class, () -> authService.validateToken("invalid.token.here"));
    }
}

