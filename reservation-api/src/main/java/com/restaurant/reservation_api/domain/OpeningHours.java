package com.restaurant.reservation_api.domain;

import java.time.DayOfWeek;
import java.time.LocalTime;

import jakarta.persistence.Embeddable;

@Embeddable
public class OpeningHours {

    private DayOfWeek weekDay;
    private LocalTime openTime;
    private LocalTime closeTime;

    public OpeningHours() {
    }

    public OpeningHours(DayOfWeek weekDay, LocalTime openTime, LocalTime closeTime) {
        this.weekDay = weekDay;
        this.openTime = openTime;
        this.closeTime = closeTime;
    }

    public DayOfWeek getWeekDay() {
        return weekDay;
    }

    public void setWeekDay(DayOfWeek weekDay) {
        this.weekDay = weekDay;
    }

    public LocalTime getOpenTime() {
        return openTime;
    }

    public void setOpenTime(LocalTime openTime) {
        this.openTime = openTime;
    }

    public LocalTime getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(LocalTime closeTime) {
        this.closeTime = closeTime;
    }
}
package com.restaurant.reservation_api.domain;

import java.time.DayOfWeek;
import java.time.LocalTime;

import jakarta.persistence.Embeddable;

@Embeddable
public class OpeningHours {

    private DayOfWeek weekDay;
    private LocalTime openTime;
    private LocalTime closeTime;

    public OpeningHours() {
    }

    public OpeningHours(DayOfWeek weekDay, LocalTime openTime, LocalTime closeTime) {
        this.weekDay = weekDay;
        this.openTime = openTime;
        this.closeTime = closeTime;
    }

    public DayOfWeek getWeekDay() {
        return weekDay;
    }

    public void setWeekDay(DayOfWeek weekDay) {
        this.weekDay = weekDay;
    }

    public LocalTime getOpenTime() {
        return openTime;
    }

    public void setOpenTime(LocalTime openTime) {
        this.openTime = openTime;
    }

    public LocalTime getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(LocalTime closeTime) {
        this.closeTime = closeTime;
    }
}
