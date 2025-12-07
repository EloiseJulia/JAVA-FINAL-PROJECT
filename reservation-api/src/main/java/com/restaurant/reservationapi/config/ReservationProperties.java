package com.restaurant.reservationapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Application-level knobs for reservation behavior.
 */
@Component
@ConfigurationProperties(prefix = "reservation")
public class ReservationProperties {

    /**
     * Default slot length in minutes for a reservation.
     */
    private int slotDurationMinutes = 120;

    public int getSlotDurationMinutes() {
        return slotDurationMinutes;
    }

    public void setSlotDurationMinutes(int slotDurationMinutes) {
        this.slotDurationMinutes = slotDurationMinutes;
    }
}
