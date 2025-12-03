package com.restaurant.dto.response;

import com.restaurant.model.ReservationStatus;
import java.time.LocalDateTime;

public class ReservationResponse {
    private Long id;
    private LocalDateTime reservationTime;
    private Integer numberOfGuests;
    private ReservationStatus status;
    private String specialRequests;
    private Long customerId;
    private String customerName;
    private Long tableId;
    private String tableNumber;
    private Long restaurantId;
    private String restaurantName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public ReservationResponse() {}
    
    public ReservationResponse(Long id, LocalDateTime reservationTime, Integer numberOfGuests,
                              ReservationStatus status, String specialRequests,
                              Long customerId, String customerName,
                              Long tableId, String tableNumber,
                              Long restaurantId, String restaurantName,
                              LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.reservationTime = reservationTime;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
        this.specialRequests = specialRequests;
        this.customerId = customerId;
        this.customerName = customerName;
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // Getters and Setters
    public Long getId() { 
        return id; 
    }
    public void setId(Long id) { 
        this.id = id; 
    }
    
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
    
    public ReservationStatus getStatus() { 
        return status; 
    }
    public void setStatus(ReservationStatus status) { 
        this.status = status; 
    }
    
    public String getSpecialRequests() { 
        return specialRequests; 
    }
    public void setSpecialRequests(String specialRequests) { 
        this.specialRequests = specialRequests; 
    }
    
    public Long getCustomerId() { 
        return customerId; 
    }
    public void setCustomerId(Long customerId) { 
        this.customerId = customerId; 
    }
    
    public String getCustomerName() { 
        return customerName; 
    }
    public void setCustomerName(String customerName) { 
        this.customerName = customerName; 
    }
    
    public Long getTableId() { 
        return tableId; 
    }
    public void setTableId(Long tableId) { 
        this.tableId = tableId; 
    }
    
    public String getTableNumber() { 
        return tableNumber; 
    }
    public void setTableNumber(String tableNumber) { 
        this.tableNumber = tableNumber; 
    }
    
    public Long getRestaurantId() { 
        return restaurantId; 
    }
    public void setRestaurantId(Long restaurantId) { 
        this.restaurantId = restaurantId; 
    }
    
    public String getRestaurantName() { 
        return restaurantName; 
    }
    public void setRestaurantName(String restaurantName) { 
        this.restaurantName = restaurantName; 
    }
    
    public LocalDateTime getCreatedAt() { 
        return createdAt; 
    }
    public void setCreatedAt(LocalDateTime createdAt) { 
        this.createdAt = createdAt; 
    }
    
    public LocalDateTime getUpdatedAt() { 
        return updatedAt; 
    }
    public void setUpdatedAt(LocalDateTime updatedAt) { 
        this.updatedAt = updatedAt; 
    }
}
