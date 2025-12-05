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

        // fix：Safe handling of null values (Defensive Programming)
        // Prevent NullPointerException caused by incomplete data
        if (reservation.getCustomer() != null) {
            this.customerName = reservation.getCustomer().getFirstName() + " " + 
                              reservation.getCustomer().getLastName();
        } else {
            this.customerName = "Unknown Customer";
        }

        if (reservation.getTable() != null) {
            this.tableNumber = reservation.getTable().getTableNumber();
        } else {
            this.tableNumber = 0; // 0 indicates that no table has been assigned or that the data is abnormal.
        }
    }

    // --- Getters ---

    public Long getId() {
        return id;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public Integer getGuestCount() {
        return guestCount;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }
}