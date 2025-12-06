package com.restaurant.dto.response;

import com.restaurant.model.ReservationStatus;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservationResponse {
    public Long id;
    public LocalDate date;
    public LocalTime time;
    public int numGuests;
    public int durationMinutes;
    public ReservationStatus status;
    public Long tableId;
    public Long customerId;

    public ReservationResponse(Long id, LocalDate date, LocalTime time, int numGuests, int durationMinutes, ReservationStatus status, Long tableId, Long customerId) {
        this.id=id; this.date=date; this.time=time; this.numGuests=numGuests; this.durationMinutes=durationMinutes; this.status=status; this.tableId=tableId; this.customerId=customerId;
    }
}
