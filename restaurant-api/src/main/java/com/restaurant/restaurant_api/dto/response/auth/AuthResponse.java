package com.restaurant.restaurant_api.dto.response.auth;

import com.restaurant.restaurant_api.model.enums.UserRole;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private UserRole role;
    private String message;

    // Helper method to get full name
    public String getFullName() {
        return firstName + " " + lastName;
    }
}