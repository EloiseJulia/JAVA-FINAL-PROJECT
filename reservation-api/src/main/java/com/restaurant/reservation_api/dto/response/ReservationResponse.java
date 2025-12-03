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

    // 构造函数
    public ReservationResponse(Reservation reservation) {
        this.id = reservation.getId();
        this.dateTime = reservation.getDateTime();
        this.guestCount = reservation.getGuestCount();
        this.status = reservation.getStatus();

        // 修复：安全的空值处理 (Defensive Programming)
        // 防止因为数据不完整导致的 NullPointerException
        if (reservation.getCustomer() != null) {
            this.customerName = reservation.getCustomer().getFirstName() + " " + 
                              reservation.getCustomer().getLastName();
        } else {
            this.customerName = "Unknown Customer"; // 兜底方案
        }

        if (reservation.getTable() != null) {
            this.tableNumber = reservation.getTable().getTableNumber();
        } else {
            this.tableNumber = 0; // 0 表示没有分配桌子或数据异常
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