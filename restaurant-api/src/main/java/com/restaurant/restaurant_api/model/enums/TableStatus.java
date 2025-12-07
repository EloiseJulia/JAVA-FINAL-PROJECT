package com.restaurant.restaurant_api.model.enums;

/**
 * Represents the status of a restaurant table
 */
public enum TableStatus {

    /**
     * Table is available for reservations
     */
    AVAILABLE("Available", "Table is available for booking"),

    /**
     * Table is currently reserved for a future time
     */
    RESERVED("Reserved", "Table is reserved for a future booking"),

    /**
     * Table is currently occupied by customers
     */
    OCCUPIED("Occupied", "Table is currently in use"),

    /**
     * Table is being cleaned after use
     */
    CLEANING("Cleaning", "Table is being cleaned"),

    /**
     * Table is under maintenance/repair
     */
    MAINTENANCE("Maintenance", "Table is under maintenance"),

    /**
     * Table is temporarily unavailable
     */
    UNAVAILABLE("Unavailable", "Table is temporarily unavailable"),

    /**
     * Table has been removed from service
     */
    OUT_OF_SERVICE("Out of Service", "Table is permanently out of service");

    private final String displayName;
    private final String description;

    TableStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if table can be reserved in this status
     */
    public boolean canBeReserved() {
        return this == AVAILABLE;
    }

    /**
     * Check if table is currently in use
     */
    public boolean isInUse() {
        return this == OCCUPIED || this == RESERVED;
    }

    /**
     * Check if table is available for immediate seating
     */
    public boolean isAvailableForSeating() {
        return this == AVAILABLE || this == CLEANING;
    }

    /**
     * Check if table is out of order
     */
    public boolean isOutOfOrder() {
        return this == MAINTENANCE || this == UNAVAILABLE || this == OUT_OF_SERVICE;
    }

    /**
     * Get next status after reservation is confirmed
     */
    public TableStatus afterReservationConfirmed() {
        return RESERVED;
    }

    /**
     * Get next status when customers arrive
     */
    public TableStatus whenCustomersArrive() {
        if (this == RESERVED || this == AVAILABLE) {
            return OCCUPIED;
        }
        return this;
    }

    /**
     * Get next status when customers leave
     */
    public TableStatus whenCustomersLeave() {
        if (this == OCCUPIED) {
            return CLEANING;
        }
        return this;
    }

    /**
     * Get next status after cleaning is complete
     */
    public TableStatus afterCleaningComplete() {
        if (this == CLEANING) {
            return AVAILABLE;
        }
        return this;
    }

    /**
     * Get all statuses that indicate table is operational
     */
    public static TableStatus[] getOperationalStatuses() {
        return new TableStatus[] { AVAILABLE, RESERVED, OCCUPIED, CLEANING };
    }

    /**
     * Get all statuses that indicate table is non-operational
     */
    public static TableStatus[] getNonOperationalStatuses() {
        return new TableStatus[] { MAINTENANCE, UNAVAILABLE, OUT_OF_SERVICE };
    }

    @Override
    public String toString() {
        return displayName;
    }
}