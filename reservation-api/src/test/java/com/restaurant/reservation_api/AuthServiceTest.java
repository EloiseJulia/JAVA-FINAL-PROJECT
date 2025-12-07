package com.restaurant.reservation_api;

import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.dto.request.RegisterRequest;
import com.restaurant.reservation_api.exception.AuthenticationException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.model.Role;
import com.restaurant.reservation_api.model.User;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.UserRepository;
import com.restaurant.reservation_api.service.AuthService;
import com.restaurant.reservation_api.service.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterCustomerSuccessfully() {
        RegisterRequest request = new RegisterRequest(
                "johndoe",
                "john@example.com",
                "password123",
                "John Doe",
                "+1234567890",
                Role.CUSTOMER);

        when(userRepository.existsByUsername("johndoe")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(customerRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(any())).thenReturn("jwtToken");

        var response = authService.register(request);

        assertNotNull(response);
        assertEquals("jwtToken", response.token());
        assertEquals("johndoe", response.username());
        assertEquals(Role.CUSTOMER, response.role());
        verify(userRepository, times(1)).save(any());
        verify(customerRepository, times(1)).save(any());
    }

    @Test
    void shouldThrowExceptionWhenUsernameAlreadyExists() {
        RegisterRequest request = new RegisterRequest(
                "johndoe",
                "john@example.com",
                "password123",
                "John Doe",
                "+1234567890",
                Role.CUSTOMER);

        when(userRepository.existsByUsername("johndoe")).thenReturn(true);

        assertThrows(ConflictException.class, () -> {
            authService.register(request);
        });
    }

    @Test
    void shouldLoginSuccessfully() {
        LoginRequest request = new LoginRequest("johndoe", "password123");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);
        when(userRepository.findByUsername("johndoe"))
                .thenReturn(Optional.of(User.builder()
                        .username("johndoe")
                        .email("john@example.com")
                        .role(Role.CUSTOMER)
                        .build()));
        when(jwtService.generateToken(any())).thenReturn("jwtToken");

        var response = authService.login(request);

        assertNotNull(response);
        assertEquals("jwtToken", response.token());
        assertEquals("johndoe", response.username());
    }

    @Test
    void shouldThrowExceptionWhenLoginWithWrongCredentials() {
        LoginRequest request = new LoginRequest("johndoe", "wrongpassword");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(AuthenticationException.class, () -> {
            authService.login(request);
        });
    }
}