package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.User;

public class AuthResponse {

    private Long id;
    private String email;
    private String role;
    private TokenResponse token;

    // Constructors
    public AuthResponse() {
    }

    public AuthResponse(User user, TokenResponse token) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.role = user.getRole().toString();
        this.token = token;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public TokenResponse getToken() {
        return token;
    }

    public void setToken(TokenResponse token) {
        this.token = token;
    }
}
