package com.restaurant.reservationapi.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Application custom configuration properties binding class
 * Explicitly declares app.xxx custom properties from application.properties
 * Eliminates IDE unknown property warnings and provides type-safe property
 * access
 */
@Data // Lombok annotation to auto-generate getters, setters, toString, etc.
@Component // Register as a Spring component for component scanning and management
@ConfigurationProperties(prefix = "app") // Bind properties prefixed with "app" from configuration file
public class AppProperties {

    // Corresponding to the app.reservation.xxx hierarchy in configuration
    private Reservation reservation;

    // Corresponding to the app.pagination.xxx hierarchy in configuration
    private Pagination pagination;

    /**
     * Reservation-related sub-configuration properties
     * Binds app.reservation.slot-duration-hours and
     * app.reservation.cancellation-cutoff-hours
     */
    @Data
    public static class Reservation {
        // Note: CamelCase property name (slotDurationHours) maps to kebab-case in
        // config file (slot-duration-hours)
        // Spring Boot automatically handles this naming conversion via relaxed binding
        // rules
        private int slotDurationHours;
        private int cancellationCutoffHours;
    }

    /**
     * Pagination-related sub-configuration properties
     * Binds app.pagination.default-page-size and app.pagination.max-page-size
     */
    @Data
    public static class Pagination {
        private int defaultPageSize;
        private int maxPageSize;
    }
}