package com.restaurant.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class CheckAvailabilityRequest {
    
    // Validation message constants
    public static final String ERROR_RESTAURANT_ID_REQUIRED = "Restaurant ID is required";
    public static final String ERROR_DATE_REQUIRED = "Date is required";
    public static final String ERROR_DATE_MUST_BE_FUTURE = "Date must be in the future";
    public static final String ERROR_NUMBER_OF_GUESTS_REQUIRED = "Number of guests is required";
    public static final String ERROR_AT_LEAST_ONE_GUEST_REQUIRED = "At least 1 guest is required";
    public static final String ERROR_MAX_GUESTS_ALLOWED = "Maximum 20 guests allowed";
    
    // Validation value constants
    public static final int MIN_GUESTS = 1;
    public static final int MAX_GUESTS = 20;
    
    @NotNull(message = ERROR_RESTAURANT_ID_REQUIRED)
    private Long restaurantId;
    
    @NotNull(message = ERROR_DATE_REQUIRED)
    @Future(message = ERROR_DATE_MUST_BE_FUTURE)
    private LocalDate date;
    
    @NotNull(message = ERROR_NUMBER_OF_GUESTS_REQUIRED)
    @Min(value = MIN_GUESTS, message = ERROR_AT_LEAST_ONE_GUEST_REQUIRED)
    @Max(value = MAX_GUESTS, message = ERROR_MAX_GUESTS_ALLOWED)
    private Integer numberOfGuests;
    
    public CheckAvailabilityRequest() {
    }
    
    public CheckAvailabilityRequest(Long restaurantId, LocalDate date, Integer numberOfGuests) {
        this.restaurantId = restaurantId;
        this.date = date;
        this.numberOfGuests = numberOfGuests;
    }
    
    // Getters and Setters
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
    
    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }
    
    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }
}