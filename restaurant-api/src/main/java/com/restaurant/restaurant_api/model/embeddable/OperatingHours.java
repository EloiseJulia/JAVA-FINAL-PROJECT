package com.restaurant.restaurant_api.model.embeddable;

import jakarta.persistence.Embeddable;

@Embeddable
public class OperatingHours {

    private String openTime;
    private String closeTime;
    private String dayOfWeek;

    public OperatingHours() {
    }

    public OperatingHours(String openTime, String closeTime, String dayOfWeek) {
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.dayOfWeek = dayOfWeek;
    }

    public String getOpenTime() {
        return openTime;
    }

    public void setOpenTime(String openTime) {
        this.openTime = openTime;
    }

    public String getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(String closeTime) {
        this.closeTime = closeTime;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }
}
