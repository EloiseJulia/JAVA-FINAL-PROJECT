package com.restaurant.dto.response;

public class CustomerResponse {
    public Long id;
    public String fullName;
    public String email;
    public String phone;
    public CustomerResponse(Long id, String fullName, String email, String phone) {
        this.id = id; this.fullName = fullName; this.email = email; this.phone = phone;
    }
}
