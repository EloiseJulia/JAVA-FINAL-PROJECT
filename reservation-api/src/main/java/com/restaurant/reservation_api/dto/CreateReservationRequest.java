package com.restaurant.reservation_api.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

import com.restaurant.reservation_api.entity.Customer;

public class CreateReservationRequest {
    @NotBlank(message = "The customer name cannot be blank")
    @Size(max = 50, message = "The customer name cannot exceed 50 characters")
    private Customer customerName;

    @NotBlank(message = "The customer phone cannot be blank")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "The customer phone format is invalid")
    private String customerPhone;

    @NotNull(message = "The reservation time cannot be null")
    @Future(message = "The reservation time must be in the future")
    private LocalDateTime reservationTime;

    @NotNull(message = "The party size cannot be null")
    @Min(value = 1, message = "The party size must be at least 1")
    private Integer partySize;

    @NotNull(message = "The restaurant ID cannot be null")
    private Long restaurantId;

    public Customer getCustomerName() {
        return customerName;
    }

    public void setCustomerName(
            @NotBlank(message = "The customer name cannot be blank") @Size(max = 50, message = "The customer name cannot exceed 50 characters") Customer customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }

    public Integer getPartySize() {
        return partySize;
    }

    public void setPartySize(Integer partySize) {
        this.partySize = partySize;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }
}