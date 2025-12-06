package com.restaurant.reservation_api.model.dto;

import com.restaurant.reservation_api.model.entity.Reservation;
import java.time.LocalDateTime;

public class ReservationResponseDTO {
    private Long id;
    private LocalDateTime reservationTime;
    private Integer guestCount;
    private String status;
    private String customerName;   // 只返回 "Alice Wonderland"，不返回整个对象
    private String restaurantName; // 只返回 "Java Bistro"
    private Integer tableNumber;   // 只返回桌号

    public ReservationResponseDTO(Reservation reservation) {
        this.id = reservation.getId();
        this.reservationTime = reservation.getReservationTime();
        this.guestCount = reservation.getGuestCount();
        this.status = reservation.getStatus().name();
        
        // 安全地获取关联信息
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

    // Getters
    public Long getId() { return id; }
    public LocalDateTime getReservationTime() { return reservationTime; }
    public Integer getGuestCount() { return guestCount; }
    public String getStatus() { return status; }
    public String getCustomerName() { return customerName; }
    public String getRestaurantName() { return restaurantName; }
    public Integer getTableNumber() { return tableNumber; }
}