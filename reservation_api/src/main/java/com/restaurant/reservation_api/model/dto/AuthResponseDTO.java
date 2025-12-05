package com.restaurant.reservation_api.model.dto;
public class AuthResponseDTO {
    private String token;
    public AuthResponseDTO(String token) { this.token = token; }
    // Getter & Setter
    public String getToken() { return token; }
}