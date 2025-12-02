package com.restaurant.reservationapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.reservation")
public class ReservationProperties {
    private int slotDurationHours;
    private int cancellationCutoffHours;

    public int getSlotDurationHours() {
        return slotDurationHours;
    }

    public void setSlotDurationHours(int slotDurationHours) {
        this.slotDurationHours = slotDurationHours;
    }

    public int getCancellationCutoffHours() {
        return cancellationCutoffHours;
    }

    public void setCancellationCutoffHours(int cancellationCutoffHours) {
        this.cancellationCutoffHours = cancellationCutoffHours;
    }
}