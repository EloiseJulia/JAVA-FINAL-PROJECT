package com.restaurant.dto.response;

import java.time.LocalDateTime;

public class CustomerResponse {
    private final Long id;
    private final String name;
    private final String email;
    private final String phone;
    private final LocalDateTime createdAt;
    
    private CustomerResponse(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.email = builder.email;
        this.phone = builder.phone;
        this.createdAt = builder.createdAt;
    }
    
    // Getters
    public Long getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    // Builder
    public static class Builder {
        private Long id;
        private String name;
        private String email;
        private String phone;
        private LocalDateTime createdAt;
        
        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        
        public Builder name(String name) {
            this.name = name;
            return this;
        }
        
        public Builder email(String email) {
            this.email = email;
            return this;
        }
        
        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }
        
        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }
        
        public CustomerResponse build() {
            return new CustomerResponse(this);
        }
    }
    
    public static Builder builder() {
        return new Builder();
    }
}