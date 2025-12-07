package com.restaurant.restaurant_api.dto.response.auth;

import com.restaurant.restaurant_api.model.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JwtResponse {
    private String accessToken;
    private String tokenType;
    private Long userId;
    private String email;
    private UserRole role;
    private String message;
}