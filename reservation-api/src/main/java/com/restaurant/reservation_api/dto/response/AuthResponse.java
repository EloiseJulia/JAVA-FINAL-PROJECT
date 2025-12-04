package com.restaurant.reservation_api.dto.response;

public class AuthResponse {
    private String token;
    private String role;
    
    public AuthResponse(String token, String role) {
        this.token = token;
        this.role = role;
    }
    // Getters
    public String getToken() { return token; }
    public String getRole() { return role; }
}