package com.restaurant.dto.customer;

/**
 * DTO used to create a new customer.
 */
public class CustomerCreateDTO {
    private String name;
    private String phone;
    private String email;

    public CustomerCreateDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
