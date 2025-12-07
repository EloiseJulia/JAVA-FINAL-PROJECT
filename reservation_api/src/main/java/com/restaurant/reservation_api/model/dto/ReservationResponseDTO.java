package com.restaurant.reservation_api.model.dto;

import com.restaurant.reservation_api.model.entity.Reservation;
import java.time.LocalDateTime;

public class ReservationResponseDTO {
    private Long id;
    private LocalDateTime reservationTime;
    private Integer guestCount;
    private String status;
    private String customerName;   
    private String restaurantName; 
    private Integer tableNumber;   

    public ReservationResponseDTO(Reservation reservation) {
        this.id = reservation.getId();
        this.reservationTime = reservation.getReservationTime();
        this.guestCount = reservation.getGuestCount();
        this.status = reservation.getStatus().name();
        
        
        if (reservation.getCustomer() != null) {
            this.customerName = reservation.getCustomer().getFirstName() + " " + reservation.getCustomer().getLastName();
        }
        
        if (reservation.getTable() != null) {
            this.tableNumber = reservation.getTable().getTableNumber();
            if (reservation.getTable().getRestaurant() != null) {
                this.restaurantName = reservation.getTable().getRestaurant().getName();
            }
        }
    }

    
    public Long getId() { return id; }
    public LocalDateTime getReservationTime() { return reservationTime; }
    public Integer getGuestCount() { return guestCount; }
    public String getStatus() { return status; }
    public String getCustomerName() { return customerName; }
    public String getRestaurantName() { return restaurantName; }
    public Integer getTableNumber() { return tableNumber; }
}