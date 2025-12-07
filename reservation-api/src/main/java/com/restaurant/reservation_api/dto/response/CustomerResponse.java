package com.restaurant.reservation_api.dto.response;

/**
 * Response DTO for customer data.
 * Entities are never exposed directly (proper encapsulation).
 */
public class CustomerResponse {
    
    private Long id;
    private String name;
    private String email;
    private String phone;
    private Integer totalReservations;
    
    public CustomerResponse() {}
    
    public CustomerResponse(Long id, String name, String email, String phone, 
                           Integer totalReservations) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.totalReservations = totalReservations;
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
    
    public Integer getTotalReservations() { 
        return totalReservations; 
    }

    // Setters
    public void setId(Long id) { 
        this.id = id; 
    }

    public void setName(String name) { 
        this.name = name; 
    }

    public void setEmail(String email) { 
        this.email = email; 
    }

    public void setPhone(String phone) { 
        this.phone = phone; 
    }
    
    public void setTotalReservations(Integer totalReservations) { 
        this.totalReservations = totalReservations; 
    }

    // Builder pattern for better readability
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private Long id;
        private String name;
        private String email;
        private String phone;
        private Integer totalReservations;
        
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
        
        public Builder totalReservations(Integer totalReservations) {
            this.totalReservations = totalReservations;
            return this;
        }
        
        public CustomerResponse build() {
            return new CustomerResponse(id, name, email, phone, totalReservations);
        }
    }
}