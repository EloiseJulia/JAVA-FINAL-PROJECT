package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.LoginRequest;
import com.restaurant.reservation_api.dto.RegisterRequest;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.entity.Role;
import com.restaurant.reservation_api.entity.User;
import com.restaurant.reservation_api.exception.DuplicateResourceException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
    
    @InjectMocks
    private AuthService authService;
    
    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;
    
    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest(
            "john_doe", "password123", "John", "Doe", "john@example.com", "1234567890"
        );
        
        loginRequest = new LoginRequest("john_doe", "password123");
        
        user = new User("john_doe", "encodedPassword", Role.USER);
        user.setId(1L);
    }
    
    @Test
    void testRegister_Success() {
        when(userRepository.findByUsername("john_doe")).thenReturn(Optional.empty());
        when(customerRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtService.generateToken(any(), any())).thenReturn("test-token");
        
        var result = authService.register(registerRequest);
        
        assertNotNull(result);
        assertEquals("test-token", result.token());
        assertEquals("john_doe", result.username());
        verify(userRepository, times(1)).save(any(User.class));
    }
    
    @Test
    void testRegister_DuplicateUsername() {
        when(userRepository.findByUsername("john_doe")).thenReturn(Optional.of(user));
        
        assertThrows(DuplicateResourceException.class, () -> {
            authService.register(registerRequest);
        });
        
        verify(userRepository, never()).save(any());
    }
    
    @Test
    void testLogin_Success() {
        when(userRepository.findByUsername("john_doe")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtService.generateToken("john_doe", "USER")).thenReturn("test-token");
        
        var result = authService.login(loginRequest);
        
        assertNotNull(result);
        assertEquals("test-token", result.token());
        assertEquals("john_doe", result.username());
    }
    
    @Test
    void testLogin_InvalidUsername() {
        when(userRepository.findByUsername("john_doe")).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> {
            authService.login(loginRequest);
        });
    }
    
    @Test
    void testLogin_InvalidPassword() {
        when(userRepository.findByUsername("john_doe")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(false);
        
        assertThrows(ResourceNotFoundException.class, () -> {
            authService.login(loginRequest);
        });
    }
}

