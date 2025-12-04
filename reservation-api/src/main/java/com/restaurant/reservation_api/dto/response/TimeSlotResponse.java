package com.restaurant.reservation_api.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public class TimeSlotResponse {

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private boolean available;
    private int availableTables;
    private int totalCapacity;
    private String recommendation; // e.g., "Good", "Limited", "Full"

    // Constructors
    public TimeSlotResponse() {
    }

    public TimeSlotResponse(LocalDateTime startTime, LocalDateTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public TimeSlotResponse(LocalDateTime startTime, LocalDateTime endTime,
            boolean available, int availableTables, int totalCapacity) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.available = available;
        this.availableTables = availableTables;
        this.totalCapacity = totalCapacity;
        setRecommendation();
    }

    // Getters and Setters
    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
        setRecommendation();
    }

    public int getAvailableTables() {
        return availableTables;
    }

    public void setAvailableTables(int availableTables) {
        this.availableTables = availableTables;
        setRecommendation();
    }

    public int getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(int totalCapacity) {
        this.totalCapacity = totalCapacity;
        setRecommendation();
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    private void setRecommendation() {
        if (!available) {
            recommendation = "Unavailable";
        } else if (availableTables >= 3) {
            recommendation = "Good";
        } else if (availableTables >= 1) {
            recommendation = "Limited";
        } else {
            recommendation = "Full";
        }
    }
}