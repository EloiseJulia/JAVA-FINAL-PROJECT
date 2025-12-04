package com.restaurant.service;

import com.restaurant.dto.request.RegisterRequest;
import com.restaurant.dto.response.LoginResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.entity.User;
import com.restaurant.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User registerUser(RegisterRequest request, String encodedPassword) {
        validateUserUniqueness(request);

        User user = new User(
                request.getUsername(),
                encodedPassword,
                request.getFullName(),
                request.getEmail(),
                request.getPhone(),
                "USER");

        return userRepository.save(user);
    }

    public User getUserById(Long id) {
        return findUserById(id);
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
    }

    public LoginResponse createLoginResponse(String token, String username,
            Collection<? extends GrantedAuthority> authorities, Long userId, String fullName) {
        String role = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth.startsWith("ROLE_"))
                .map(auth -> auth.substring(5))
                .findFirst()
                .orElse("USER");

        return new LoginResponse(token, username, role, userId, fullName);
    }

    private void validateUserUniqueness(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username is already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email is already in use");
        }
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}