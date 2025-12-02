package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import java.time.LocalDateTime;

public class ReservationResponse {

    private Long id;
    private LocalDateTime dateTime;
    private Integer guestCount;
    private ReservationStatus status;
    private String customerName; // 只返回名字，不返回整个 Customer 对象
    private Integer tableNumber; // 只返回桌号

    public ReservationResponse(Reservation reservation) {
        this.id = reservation.getId();
        this.dateTime = reservation.getDateTime();
        this.guestCount = reservation.getGuestCount();
        this.status = reservation.getStatus();
        this.customerName = reservation.getCustomer().getFirstName() + " " + reservation.getCustomer().getLastName();
        this.tableNumber = reservation.getTable().getTableNumber();
    }

    // Getters
    public Long getId() { return id; }
    public LocalDateTime getDateTime() { return dateTime; }
    public Integer getGuestCount() { return guestCount; }
    public ReservationStatus getStatus() { return status; }
    public String getCustomerName() { return customerName; }
    public Integer getTableNumber() { return tableNumber; }
}