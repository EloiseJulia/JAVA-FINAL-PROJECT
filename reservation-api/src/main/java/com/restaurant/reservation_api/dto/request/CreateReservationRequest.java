package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for creating a reservation with all business rule validations.
 * No magic numbers - all constraints defined as constants.
 */
public class CreateReservationRequest {
    
    private static final int MIN_GUESTS = 1;
    private static final int MAX_GUESTS = 20;
    
    @NotNull(message = "Customer ID is required")
    private Long customerId;
    
    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;
    
    @NotNull(message = "Table ID is required")
    private Long tableId;
    
    @NotNull(message = "Reservation date is required")
    @FutureOrPresent(message = "Reservation date cannot be in the past")
    private LocalDate date;
    
    @NotNull(message = "Reservation time is required")
    private LocalTime time;
    
    @NotNull(message = "Number of guests is required")
    @Min(value = MIN_GUESTS, message = "At least {value} guest is required")
    @Max(value = MAX_GUESTS, message = "Cannot exceed {value} guests per reservation")
    private Integer numberOfGuests;
    
    public CreateReservationRequest() {}
    
    public CreateReservationRequest(Long customerId, Long restaurantId, Long tableId,
                                   LocalDate date, LocalTime time, Integer numberOfGuests) {
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.tableId = tableId;
        this.date = date;
        this.time = time;
        this.numberOfGuests = numberOfGuests;
    }
    
    // Getters and Setters
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    
    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
    
    public Long getTableId() { return tableId; }
    public void setTableId(Long tableId) { this.tableId = tableId; }
    
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
    
    public Integer getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(Integer numberOfGuests) { 
        this.numberOfGuests = numberOfGuests; 
    }
}