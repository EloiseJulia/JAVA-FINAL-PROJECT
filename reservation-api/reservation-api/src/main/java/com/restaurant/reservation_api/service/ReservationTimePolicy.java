package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Restaurant;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class ReservationTimePolicy {

    private static final Duration SLOT_DURATION = Duration.ofHours(2);

    public Duration slotDuration() {
        return SLOT_DURATION;
    }

    public LocalDateTime calculateEnd(LocalDateTime start) {
        return start.plus(SLOT_DURATION);
    }

    public void validateOpeningHours(Restaurant restaurant) {
        LocalTime opening = restaurant.getOpeningTime();
        LocalTime closing = restaurant.getClosingTime();
        if (!closing.isAfter(opening)) {
            throw new ValidationException("Closing time must be after opening time");
        }
    }

    public boolean isWithinOperatingHours(Restaurant restaurant, LocalDateTime start, LocalDateTime end) {
        LocalTime opening = restaurant.getOpeningTime();
        LocalTime closing = restaurant.getClosingTime();
        LocalTime startTime = start.toLocalTime();
        LocalTime endTime = end.toLocalTime();
        return !startTime.isBefore(opening) && !endTime.isAfter(closing);
    }
}
