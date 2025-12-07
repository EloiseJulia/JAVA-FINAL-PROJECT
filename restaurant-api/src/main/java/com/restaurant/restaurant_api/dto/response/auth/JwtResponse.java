package com.restaurant.restaurant_api.dto.response.auth;

import com.restaurant.restaurant_api.model.enums.UserRole;

public class JwtResponse {
    private String accessToken;
    private String tokenType;
    private Long userId;
    private String email;
    private UserRole role;
    private String message;

    public JwtResponse() {
    }

    public JwtResponse(String accessToken, String tokenType, Long userId, String email, UserRole role, String message) {
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.userId = userId;
        this.email = email;
        this.role = role;
        this.message = message;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // Builder class
    public static class Builder {
        private String accessToken;
        private String tokenType;
        private Long userId;
        private String email;
        private UserRole role;
        private String message;

        public Builder accessToken(String accessToken) {
            this.accessToken = accessToken;
            return this;
        }

        public Builder tokenType(String tokenType) {
            this.tokenType = tokenType;
            return this;
        }

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder role(UserRole role) {
            this.role = role;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public JwtResponse build() {
            return new JwtResponse(accessToken, tokenType, userId, email, role, message);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}