package com.restaurant.reservation_api.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;
public class CreateReservationRequest {
    @NotNull private Long customerId;
    @NotNull private Long restaurantId;
    @NotNull @FutureOrPresent(message = "Cannot book in the past") private LocalDate date;
    @NotNull private LocalTime time;
    @Min(value = 1) private Integer partySize;
    public Long getCustomerId() {
        return customerId;
    }
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    public Long getRestaurantId() {
        return restaurantId;
    }
    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }
    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        this.date = date;
    }
    public LocalTime getTime() {
        return time;
    }
    public void setTime(LocalTime time) {
        this.time = time;
    }
    public Integer getPartySize() {
        return partySize;
    }
    public void setPartySize(Integer partySize) {
        this.partySize = partySize;
    }
    
}