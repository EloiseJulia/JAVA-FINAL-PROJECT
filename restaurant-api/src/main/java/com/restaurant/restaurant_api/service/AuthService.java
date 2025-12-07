package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.request.auth.LoginRequest;
import com.restaurant.restaurant_api.dto.request.auth.RegisterRequest;
import com.restaurant.restaurant_api.dto.response.auth.AuthResponse;
import com.restaurant.restaurant_api.dto.response.auth.JwtResponse;
import com.restaurant.restaurant_api.model.entity.Customer;

public interface AuthService {

    Customer authenticate(String email, String password);

    String generateToken(Customer user);

    boolean validateToken(String token);

    AuthResponse register(RegisterRequest registerRequest);

    JwtResponse login(LoginRequest loginRequest);

}
