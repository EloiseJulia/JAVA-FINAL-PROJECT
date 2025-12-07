package com.restaurant.restaurant_api.dto.response.reservation;

public class ReservationSummaryResponse {

    private Long id;
    private String dateTime;
    private String status;

    public ReservationSummaryResponse(Long id, String dateTime, String status) {
        this.id = id;
        this.dateTime = dateTime;
        this.status = status;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
