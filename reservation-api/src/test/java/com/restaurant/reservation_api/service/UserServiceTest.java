package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.RegisterRequestDTO;
import com.restaurant.reservation_api.entity.Role;
import com.restaurant.reservation_api.entity.User;
import com.restaurant.reservation_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private RegisterRequestDTO registerRequestDTO;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword");
        testUser.setRole(Role.USER);

        registerRequestDTO = new RegisterRequestDTO();
        registerRequestDTO.setUsername("newuser");
        registerRequestDTO.setPassword("plainPassword");
    }

    @Test
    void register_ShouldSaveUserWithEncodedPasswordAndUserRole() {
        when(passwordEncoder.encode("plainPassword")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        User result = userService.register(registerRequestDTO);

        verify(passwordEncoder).encode("plainPassword");
        verify(userRepository).save(any(User.class));
        
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("newuser");
        assertThat(result.getPassword()).isEqualTo("encodedPassword");
        assertThat(result.getRole()).isEqualTo(Role.USER);
    }

    @Test
    void findByUsername_WhenUserExists_ShouldReturnUser() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        Optional<User> result = userService.findByUsername("testuser");

        verify(userRepository).findByUsername("testuser");
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("testuser");
    }

    @Test
    void findByUsername_WhenUserNotExists_ShouldReturnEmptyOptional() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        Optional<User> result = userService.findByUsername("nonexistent");

        verify(userRepository).findByUsername("nonexistent");
        assertThat(result).isEmpty();
    }

    @Test
    void loadUserByUsername_WhenUserExists_ShouldReturnUserDetails() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        UserDetails result = userService.loadUserByUsername("testuser");

        verify(userRepository).findByUsername("testuser");
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        assertThat(result.getPassword()).isEqualTo("encodedPassword");
    }

    @Test
    void loadUserByUsername_WhenUserNotExists_ShouldThrowUsernameNotFoundException() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.loadUserByUsername("nonexistent"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");
        
        verify(userRepository).findByUsername("nonexistent");
    }

    @Test
    void loadUserByUsername_ShouldReturnUserAsUserDetails() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        UserDetails result = userService.loadUserByUsername("testuser");

        assertThat(result).isInstanceOf(UserDetails.class);
        assertThat(result).isInstanceOf(User.class);
        assertThat(result.getAuthorities()).hasSize(1);
        assertThat(result.getAuthorities().iterator().next().getAuthority()).isEqualTo("USER");
    }

    @Test
    void register_ShouldCallRepositorySaveExactlyOnce() {
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.register(registerRequestDTO);

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void register_ShouldEncodePasswordBeforeSaving() {
        String rawPassword = "plainPassword";
        String encodedPassword = "encodedPassword123";
        
        registerRequestDTO.setPassword(rawPassword);
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(1L);
            return savedUser;
        });

        User result = userService.register(registerRequestDTO);

        verify(passwordEncoder).encode(rawPassword);
        assertThat(result.getPassword()).isEqualTo(encodedPassword);
        assertThat(result.getPassword()).isNotEqualTo(rawPassword);
    }

    @Test
    void register_ShouldAlwaysSetRoleToUser() {
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(1L);
            return savedUser;
        });

        User result = userService.register(registerRequestDTO);

        assertThat(result.getRole()).isEqualTo(Role.USER);
    }

    @Test
    void register_ShouldHandleEmptyUsername() {
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setUsername("");
        request.setPassword("password");
        
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(1L);
            return savedUser;
        });

        User result = userService.register(request);

        assertThat(result.getUsername()).isEmpty();
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_ShouldHandleNullPassword() {
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setUsername("testuser");
        request.setPassword(null);
        
        when(passwordEncoder.encode(null)).thenReturn(null);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(1L);
            return savedUser;
        });

        User result = userService.register(request);

        assertThat(result.getPassword()).isNull();
        verify(passwordEncoder).encode(null);
        verify(userRepository).save(any(User.class));
    }
}