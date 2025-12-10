package com.restaurant.reservation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.restaurant.reservation.dto.request.AuthLoginRequest;
import com.restaurant.reservation.dto.request.AuthRegisterRequest;
import com.restaurant.reservation.dto.response.AuthTokenResponse;
import com.restaurant.reservation.exception.BusinessConflictException;
import com.restaurant.reservation.model.User;
import com.restaurant.reservation.repository.UserRepository;
import com.restaurant.reservation.security.JwtUtil;
import com.restaurant.reservation.service.CustomUserDetailsService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private CustomUserDetailsService userDetailsService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerSucceeds() {
        AuthRegisterRequest request = new AuthRegisterRequest();
        request.setUsername("john");
        request.setEmail("john@example.com");
        request.setPassword("secret");

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtUtil.generateToken("john")).thenReturn("token123");

        AuthTokenResponse response = authService.register(request);

        assertThat(response.getToken()).isEqualTo("token123");
        assertThat(response.getUsername()).isEqualTo("john");
        assertThat(response.getRole()).isEqualTo("USER");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerFailsWhenUsernameExists() {
        AuthRegisterRequest request = new AuthRegisterRequest();
        request.setUsername("john");
        request.setEmail("john@example.com");
        request.setPassword("secret");

        when(userRepository.existsByUsername("john")).thenReturn(true);

        assertThrows(BusinessConflictException.class, () -> authService.register(request));
    }

    @Test
    void registerFailsWhenEmailExists() {
        AuthRegisterRequest request = new AuthRegisterRequest();
        request.setUsername("john");
        request.setEmail("john@example.com");
        request.setPassword("secret");

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThrows(BusinessConflictException.class, () -> authService.register(request));
    }

    @Test
    void loginSucceeds() {
        AuthLoginRequest request = new AuthLoginRequest();
        request.setUsername("john");
        request.setPassword("secret");
        Authentication auth = new UsernamePasswordAuthenticationToken(
            "john",
            "secret",
            List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(auth);
        when(jwtUtil.generateToken("john")).thenReturn("jwt-token");

        AuthTokenResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getRole()).isEqualTo("ROLE_USER");
        verify(authenticationManager).authenticate(any(Authentication.class));
        verify(jwtUtil).generateToken(eq("john"));
    }

    @Test
    void refreshSucceedsWithValidToken() {
        when(jwtUtil.extractUsername("oldToken")).thenReturn("john");
        var userDetails = org.springframework.security.core.userdetails.User.withUsername("john")
            .password("secret")
            .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
            .build();
        when(userDetailsService.loadUserByUsername("john")).thenReturn(userDetails);
        when(jwtUtil.validateToken("oldToken", userDetails)).thenReturn(true);
        when(jwtUtil.generateToken("john")).thenReturn("newToken");

        AuthTokenResponse response = authService.refresh("Bearer oldToken");

        assertThat(response.getToken()).isEqualTo("newToken");
        assertThat(response.getUsername()).isEqualTo("john");
    }
}
