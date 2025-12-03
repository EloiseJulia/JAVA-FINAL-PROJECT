package com.restaurant.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class CreateReservationRequest {
    
    @NotNull(message = "Reservation time is required")
    @Future(message = "Reservation time must be in the future")
    private LocalDateTime reservationTime;
    
    @NotNull(message = "Number of guests is required")
    @Min(value = 1, message = "Number of guests must be at least 1")
    private Integer numberOfGuests;
    
    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;
    
    @NotNull(message = "Customer ID is required")
    private Long customerId;
    
    private String specialRequests;
    
    // Constructors
    public CreateReservationRequest() {}
    
    public CreateReservationRequest(LocalDateTime reservationTime, Integer numberOfGuests, 
                                   Long restaurantId, Long customerId, String specialRequests) {
        this.reservationTime = reservationTime;
        this.numberOfGuests = numberOfGuests;
        this.restaurantId = restaurantId;
        this.customerId = customerId;
        this.specialRequests = specialRequests;
    }
    
    // Getters and Setters
    public LocalDateTime getReservationTime() { 
        return reservationTime; 
    }
    public void setReservationTime(LocalDateTime reservationTime) { 
        this.reservationTime = reservationTime; 
    }
    
    public Integer getNumberOfGuests() { 
        return numberOfGuests; 
    }
    public void setNumberOfGuests(Integer numberOfGuests) { 
        this.numberOfGuests = numberOfGuests; 
    }
    
    public Long getRestaurantId() { 
        return restaurantId; 
    }
    public void setRestaurantId(Long restaurantId) { 
        this.restaurantId = restaurantId; 
    }
    
    public Long getCustomerId() { 
        return customerId; 
    }
    public void setCustomerId(Long customerId) { 
        this.customerId = customerId; 
    }
    
    public String getSpecialRequests() { 
        return specialRequests; 
    }
    public void setSpecialRequests(String specialRequests) { 
        this.specialRequests = specialRequests; 
    }
}
