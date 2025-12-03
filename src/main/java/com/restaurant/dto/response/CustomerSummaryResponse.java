package com.restaurant.dto.response;

// 解决了您遇到的 "id is not used" 警告
public class CustomerSummaryResponse {

    private Long id;
    private String name;
    private String email;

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
}