package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.AuthLoginRequestDTO;
import com.restaurant.reservationapi.dto.request.AuthRegisterRequestDTO;
import com.restaurant.reservationapi.dto.response.AuthResponseDTO;
import com.restaurant.reservationapi.dto.response.CustomerResponseDTO;
import com.restaurant.reservationapi.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth", description = "Authentication APIs")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Register a new customer account")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponseDTO register(@Valid @RequestBody AuthRegisterRequestDTO request) {
        return authService.register(request);
    }

    @Operation(summary = "Login and obtain JWT token")
    @PostMapping("/login")
    public AuthResponseDTO login(@Valid @RequestBody AuthLoginRequestDTO request) {
        return authService.login(request);
    }

    @Operation(summary = "Get current authenticated customer profile")
    @GetMapping("/me")
    public CustomerResponseDTO me(@AuthenticationPrincipal UserDetails userDetails) {
        return authService.getCurrentCustomer(userDetails.getUsername());
    }
}



