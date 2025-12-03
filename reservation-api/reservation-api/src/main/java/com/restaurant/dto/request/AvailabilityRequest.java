package com.restaurant.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.*;

public class AvailabilityRequest {
    @NotNull
    @FutureOrPresent
    private LocalDate reservationDate;

    @NotNull
    private LocalTime startTime;

    @NotNull
    private LocalTime endTime;

    @NotNull
    @Min(value = 1)
    @Max(value = 20)
    private Integer numberOfGuests;

    private Boolean allowTableSharing = false;

    private String tableType;

    private String area;

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public Boolean getAllowTableSharing() {
        return allowTableSharing;
    }

    public void setAllowTableSharing(Boolean allowTableSharing) {
        this.allowTableSharing = allowTableSharing;
    }

    public String getTableType() {
        return tableType;
    }

    public void setTableType(String tableType) {
        this.tableType = tableType;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

}
