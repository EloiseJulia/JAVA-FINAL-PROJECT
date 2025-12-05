package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.model.dto.AuthResponseDTO;
import com.restaurant.reservation_api.model.dto.LoginRequestDTO;
import com.restaurant.reservation_api.util.JwtUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public AuthController(AuthenticationManager authenticationManager, JwtUtils jwtUtils) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody LoginRequestDTO loginRequest) {
        // 1. 验证用户名和密码
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        // 2. 如果验证通过，生成 Token
        if (authentication.isAuthenticated()) {
            String token = jwtUtils.generateToken(loginRequest.getEmail());
            return ResponseEntity.ok(new AuthResponseDTO(token));
        } else {
            throw new RuntimeException("Invalid login credentials");
        }
    }
}