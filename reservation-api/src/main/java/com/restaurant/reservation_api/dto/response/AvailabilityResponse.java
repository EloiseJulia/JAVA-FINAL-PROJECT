package com.restaurant.reservation_api.dto.response;

import java.util.List;

public class AvailabilityResponse {

    private Long restaurantId;
    private String restaurantName;
    private String date;
    private Integer numberOfGuests;
    private Integer durationMinutes;
    private List<TimeSlotResponse> timeSlots;
    private Integer totalAvailableSlots;
    private Integer recommendedSlots;

    // Constructors
    public AvailabilityResponse() {
    }

    public AvailabilityResponse(Long restaurantId, String restaurantName, String date,
            Integer numberOfGuests, Integer durationMinutes) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.date = date;
        this.numberOfGuests = numberOfGuests;
        this.durationMinutes = durationMinutes;
    }

    // Getters and Setters
    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public List<TimeSlotResponse> getTimeSlots() {
        return timeSlots;
    }

    public void setTimeSlots(List<TimeSlotResponse> timeSlots) {
        this.timeSlots = timeSlots;
        if (timeSlots != null) {
            this.totalAvailableSlots = (int) timeSlots.stream()
                    .filter(TimeSlotResponse::isAvailable)
                    .count();
            this.recommendedSlots = (int) timeSlots.stream()
                    .filter(slot -> slot.isAvailable() && "Good".equals(slot.getRecommendation()))
                    .count();
        }
    }

    public Integer getTotalAvailableSlots() {
        return totalAvailableSlots;
    }

    public void setTotalAvailableSlots(Integer totalAvailableSlots) {
        this.totalAvailableSlots = totalAvailableSlots;
    }

    public Integer getRecommendedSlots() {
        return recommendedSlots;
    }

    public void setRecommendedSlots(Integer recommendedSlots) {
        this.recommendedSlots = recommendedSlots;
    }
}