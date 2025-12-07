package com.restaurant.dto.request;

import java.time.LocalDateTime;

public class ReservationRequest {
    private Long customerId;
    private Long tableId;
    private LocalDateTime reservationTime;
    private int guests;

    // getter / setter
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getTableId() { return tableId; }
    public void setTableId(Long tableId) { this.tableId = tableId; }

    public LocalDateTime getReservationTime() { return reservationTime; }
    public void setReservationTime(LocalDateTime reservationTime) { this.reservationTime = reservationTime; }

    public int getGuests() { return guests; }
    public void setGuests(int guests) { this.guests = guests; }
}
