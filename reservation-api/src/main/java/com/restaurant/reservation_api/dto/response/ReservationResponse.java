package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import java.time.LocalDateTime;

public class ReservationResponse {

    private Long id;
    private LocalDateTime dateTime;
    private Integer guestCount;
    private ReservationStatus status;
    private String customerName;
    private Integer tableNumber;

    public ReservationResponse(Reservation reservation) {
        this.id = reservation.getId();
        this.dateTime = reservation.getDateTime();
        this.guestCount = reservation.getGuestCount();
        this.status = reservation.getStatus();
        this.customerName = extractCustomerName(reservation);
        this.tableNumber = extractTableNumber(reservation);
    }

    private String extractCustomerName(Reservation reservation) {
        if (reservation.getCustomer() != null) {
            return reservation.getCustomer().getFirstName() + " " + 
                   reservation.getCustomer().getLastName();
        }
        return "Unknown Customer";
    }

    private Integer extractTableNumber(Reservation reservation) {
        if (reservation.getTable() != null) {
            return reservation.getTable().getTableNumber();
        }
        return 0;
    }

    // --- Getters ---
    public Long getId() { return id; }
    public LocalDateTime getDateTime() { return dateTime; }
    public Integer getGuestCount() { return guestCount; }
    public ReservationStatus getStatus() { return status; }
    public String getCustomerName() { return customerName; }
    public Integer getTableNumber() { return tableNumber; }
}