package com.restaurant.reservation_api.dto.response;

// Create for avoiding private information(like phone number) of customer being exposed in the response.
public class CustomerSummaryResponse {
    private Long id;
    private String fullName;
    private String email;

    private CustomerSummaryResponse(Builder builder) {
        this.id = builder.id;
        this.fullName = builder.fullName;
        this.email = builder.email;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String fullName;
        private String email;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public CustomerSummaryResponse build() {
            return new CustomerSummaryResponse(this);
        }
    }

    // Getter
    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }
}
